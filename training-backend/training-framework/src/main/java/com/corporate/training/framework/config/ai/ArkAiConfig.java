package com.corporate.training.framework.config.ai;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * Ark AI bean configuration.
 */
@Configuration
public class ArkAiConfig
{
    @Bean(name = "arkRestTemplate")
    public RestTemplate arkRestTemplate(ArkAiProperties arkAiProperties)
    {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(arkAiProperties.getConnectTimeout());
        factory.setReadTimeout(arkAiProperties.getReadTimeout());
        return new RestTemplate(factory);
    }
}
