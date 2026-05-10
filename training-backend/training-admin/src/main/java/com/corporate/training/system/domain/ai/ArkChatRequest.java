package com.corporate.training.system.domain.ai;

import java.math.BigDecimal;
import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * AI chat request body.
 */
public class ArkChatRequest
{
    @NotBlank(message = "提问内容不能为空")
    @Size(max = 4000, message = "提问内容不能超过4000个字符")
    private String prompt;

    @DecimalMin(value = "0.0", message = "temperature 不能小于 0")
    @DecimalMax(value = "2.0", message = "temperature 不能大于 2")
    private BigDecimal temperature;

    @Min(value = 1, message = "maxOutputTokens 不能小于 1")
    @Max(value = 8192, message = "maxOutputTokens 不能大于 8192")
    private Integer maxOutputTokens;

    private Boolean enableWebSearch = Boolean.FALSE;

    @Min(value = 1, message = "webSearchMaxKeywords 不能小于 1")
    @Max(value = 10, message = "webSearchMaxKeywords 不能大于 10")
    private Integer webSearchMaxKeywords = 3;

    public String getPrompt()
    {
        return prompt;
    }

    public void setPrompt(String prompt)
    {
        this.prompt = prompt;
    }

    public BigDecimal getTemperature()
    {
        return temperature;
    }

    public void setTemperature(BigDecimal temperature)
    {
        this.temperature = temperature;
    }

    public Integer getMaxOutputTokens()
    {
        return maxOutputTokens;
    }

    public void setMaxOutputTokens(Integer maxOutputTokens)
    {
        this.maxOutputTokens = maxOutputTokens;
    }

    public Boolean getEnableWebSearch()
    {
        return enableWebSearch;
    }

    public void setEnableWebSearch(Boolean enableWebSearch)
    {
        this.enableWebSearch = enableWebSearch;
    }

    public Integer getWebSearchMaxKeywords()
    {
        return webSearchMaxKeywords;
    }

    public void setWebSearchMaxKeywords(Integer webSearchMaxKeywords)
    {
        this.webSearchMaxKeywords = webSearchMaxKeywords;
    }
}
