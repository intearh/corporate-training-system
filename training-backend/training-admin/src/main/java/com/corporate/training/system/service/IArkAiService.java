package com.corporate.training.system.service;

import com.corporate.training.system.domain.ai.ArkChatRequest;
import com.corporate.training.system.domain.ai.ArkChatResponse;

/**
 * Ark AI service.
 */
public interface IArkAiService
{
    /**
     * Send prompt to Ark hosted model and return generated text.
     *
     * @param request chat request
     * @return chat response
     */
    ArkChatResponse chat(ArkChatRequest request);
}
