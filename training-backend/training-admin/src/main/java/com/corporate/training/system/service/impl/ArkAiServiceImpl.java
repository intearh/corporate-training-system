package com.corporate.training.system.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.corporate.training.common.exception.ServiceException;
import com.corporate.training.common.utils.StringUtils;
import com.corporate.training.framework.config.ai.ArkAiProperties;
import com.corporate.training.system.domain.ai.ArkChatRequest;
import com.corporate.training.system.domain.ai.ArkChatResponse;
import com.corporate.training.system.service.IArkAiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

/**
 * Ark AI service implementation.
 */
@Service
public class ArkAiServiceImpl implements IArkAiService
{
    private static final Logger log = LoggerFactory.getLogger(ArkAiServiceImpl.class);

    private final RestTemplate arkRestTemplate;

    private final ArkAiProperties arkAiProperties;

    @Autowired
    public ArkAiServiceImpl(@Qualifier("arkRestTemplate") RestTemplate arkRestTemplate, ArkAiProperties arkAiProperties)
    {
        this.arkRestTemplate = arkRestTemplate;
        this.arkAiProperties = arkAiProperties;
    }

    @Override
    public ArkChatResponse chat(ArkChatRequest request)
    {
        validateConfiguration();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(arkAiProperties.getApiKey());

        HttpEntity<String> httpEntity = new HttpEntity<String>(buildRequestBody(request).toJSONString(), headers);
        try
        {
            ResponseEntity<String> responseEntity = arkRestTemplate.exchange(arkAiProperties.getResponsesUrl(), HttpMethod.POST, httpEntity, String.class);
            return parseResponse(responseEntity.getBody());
        }
        catch (HttpStatusCodeException e)
        {
            log.error("Ark AI request failed, status: {}, body: {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new ServiceException(buildRemoteErrorMessage(e.getResponseBodyAsString()));
        }
        catch (Exception e)
        {
            log.error("Ark AI invocation failed", e);
            throw new ServiceException("调用火山方舟 DeepSeek 服务失败: " + e.getMessage());
        }
    }

    private void validateConfiguration()
    {
        if (!arkAiProperties.isEnabled())
        {
            throw new ServiceException("火山方舟 AI 能力未启用");
        }
        if (StringUtils.isEmpty(arkAiProperties.getApiKey()))
        {
            throw new ServiceException("未配置 ARK_API_KEY，请先设置环境变量或 ark.ai.api-key");
        }
        if (StringUtils.isEmpty(arkAiProperties.getModel()))
        {
            throw new ServiceException("未配置火山方舟模型接入点，请检查 ark.ai.model");
        }
    }

    private JSONObject buildRequestBody(ArkChatRequest request)
    {
        JSONObject body = new JSONObject();
        body.put("model", arkAiProperties.getModel());
        body.put("stream", false);

        JSONArray input = new JSONArray();
        if (StringUtils.isNotEmpty(arkAiProperties.getSystemPrompt()))
        {
            input.add(buildInputMessage("system", arkAiProperties.getSystemPrompt()));
        }
        input.add(buildInputMessage("user", request.getPrompt()));
        body.put("input", input);

        if (request.getTemperature() != null)
        {
            body.put("temperature", request.getTemperature());
        }
        if (request.getMaxOutputTokens() != null)
        {
            body.put("max_output_tokens", request.getMaxOutputTokens());
        }
        if (Boolean.TRUE.equals(request.getEnableWebSearch()))
        {
            JSONArray tools = new JSONArray();
            JSONObject webSearch = new JSONObject();
            webSearch.put("type", "web_search");
            webSearch.put("max_keyword", request.getWebSearchMaxKeywords());
            tools.add(webSearch);
            body.put("tools", tools);
        }
        return body;
    }

    private JSONObject buildInputMessage(String role, String text)
    {
        JSONObject message = new JSONObject();
        message.put("role", role);

        JSONArray content = new JSONArray();
        JSONObject inputText = new JSONObject();
        inputText.put("type", "input_text");
        inputText.put("text", text);
        content.add(inputText);

        message.put("content", content);
        return message;
    }

    private ArkChatResponse parseResponse(String responseBody)
    {
        if (StringUtils.isEmpty(responseBody))
        {
            throw new ServiceException("火山方舟返回内容为空");
        }

        JSONObject responseJson = JSON.parseObject(responseBody);
        JSONObject error = responseJson.getJSONObject("error");
        if (error != null)
        {
            String message = error.getString("message");
            throw new ServiceException(StringUtils.isEmpty(message) ? "火山方舟返回错误" : message);
        }

        String content = extractOutputText(responseJson);
        if (StringUtils.isEmpty(content))
        {
            throw new ServiceException("火山方舟未返回可解析的文本内容");
        }

        ArkChatResponse response = new ArkChatResponse();
        response.setRequestId(responseJson.getString("id"));
        response.setModel(responseJson.getString("model"));
        response.setStatus(responseJson.getString("status"));
        response.setContent(content);
        return response;
    }

    private String extractOutputText(JSONObject responseJson)
    {
        String outputText = responseJson.getString("output_text");
        if (StringUtils.isNotEmpty(outputText))
        {
            return outputText;
        }

        JSONArray output = responseJson.getJSONArray("output");
        if (output == null || output.isEmpty())
        {
            return null;
        }

        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < output.size(); i++)
        {
            JSONObject outputItem = output.getJSONObject(i);
            JSONArray content = outputItem.getJSONArray("content");
            if (content == null || content.isEmpty())
            {
                continue;
            }
            for (int j = 0; j < content.size(); j++)
            {
                JSONObject contentItem = content.getJSONObject(j);
                String type = contentItem.getString("type");
                if ("output_text".equals(type))
                {
                    appendText(builder, contentItem.getString("text"));
                    continue;
                }

                JSONObject textObject = contentItem.getJSONObject("text");
                if (textObject != null)
                {
                    appendText(builder, textObject.getString("value"));
                }
            }
        }

        if (builder.length() == 0)
        {
            return null;
        }
        return builder.toString().trim();
    }

    private void appendText(StringBuilder builder, String text)
    {
        if (StringUtils.isEmpty(text))
        {
            return;
        }
        if (builder.length() > 0)
        {
            builder.append(System.lineSeparator()).append(System.lineSeparator());
        }
        builder.append(text.trim());
    }

    private String buildRemoteErrorMessage(String responseBody)
    {
        try
        {
            JSONObject responseJson = JSON.parseObject(responseBody);
            JSONObject error = responseJson.getJSONObject("error");
            if (error != null && StringUtils.isNotEmpty(error.getString("message")))
            {
                return "调用火山方舟 DeepSeek 服务失败: " + error.getString("message");
            }
        }
        catch (Exception ex)
        {
            log.debug("Failed to parse Ark AI error response", ex);
        }
        return "调用火山方舟 DeepSeek 服务失败";
    }
}
