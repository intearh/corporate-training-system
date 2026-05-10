package com.corporate.training.system.controller;

import javax.validation.Valid;
import com.corporate.training.common.core.controller.BaseController;
import com.corporate.training.common.core.domain.AjaxResult;
import com.corporate.training.system.domain.ai.ArkChatRequest;
import com.corporate.training.system.service.IArkAiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI assistant controller.
 */
@RestController
@RequestMapping("/system/ai")
public class ArkAiController extends BaseController
{
    @Autowired
    private IArkAiService arkAiService;

    /**
     * Chat with Ark hosted DeepSeek model.
     */
    @PostMapping("/chat")
    public AjaxResult chat(@Valid @RequestBody ArkChatRequest request)
    {
        return success(arkAiService.chat(request));
    }
}
