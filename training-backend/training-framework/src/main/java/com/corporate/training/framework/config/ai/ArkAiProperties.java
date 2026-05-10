package com.corporate.training.framework.config.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Ark AI related configuration.
 */
@Component
@ConfigurationProperties(prefix = "ark.ai")
public class ArkAiProperties
{
    /**
     * Whether Ark AI integration is enabled.
     */
    private boolean enabled = true;

    /**
     * Base URL of Ark Responses API.
     */
    private String baseUrl = "https://ark.cn-beijing.volces.com/api/v3";

    /**
     * API key for Ark.
     */
    private String apiKey;

    /**
     * Endpoint ID or model ID.
     */
    private String model;

    /**
     * Connect timeout in milliseconds.
     */
    private int connectTimeout = 5000;

    /**
     * Read timeout in milliseconds.
     */
    private int readTimeout = 60000;

    /**
     * Default system prompt.
     */
    private String systemPrompt = "你是企业培训管理系统的智能助手，请结合企业培训场景，给出准确、清晰、可执行的回答。";

    public boolean isEnabled()
    {
        return enabled;
    }

    public void setEnabled(boolean enabled)
    {
        this.enabled = enabled;
    }

    public String getBaseUrl()
    {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl)
    {
        this.baseUrl = baseUrl;
    }

    public String getApiKey()
    {
        return apiKey;
    }

    public void setApiKey(String apiKey)
    {
        this.apiKey = apiKey;
    }

    public String getModel()
    {
        return model;
    }

    public void setModel(String model)
    {
        this.model = model;
    }

    public int getConnectTimeout()
    {
        return connectTimeout;
    }

    public void setConnectTimeout(int connectTimeout)
    {
        this.connectTimeout = connectTimeout;
    }

    public int getReadTimeout()
    {
        return readTimeout;
    }

    public void setReadTimeout(int readTimeout)
    {
        this.readTimeout = readTimeout;
    }

    public String getSystemPrompt()
    {
        return systemPrompt;
    }

    public void setSystemPrompt(String systemPrompt)
    {
        this.systemPrompt = systemPrompt;
    }

    public String getResponsesUrl()
    {
        if (baseUrl.endsWith("/"))
        {
            return baseUrl + "responses";
        }
        return baseUrl + "/responses";
    }
}
