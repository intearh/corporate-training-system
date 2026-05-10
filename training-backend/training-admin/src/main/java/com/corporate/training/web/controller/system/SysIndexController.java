package com.corporate.training.web.controller.system;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.corporate.training.common.config.TrainingConfig;
import com.corporate.training.common.utils.StringUtils;

/**
 * 首页
 *
 * @author 企业培训系统开发团队
 */
@RestController
public class SysIndexController
{
    /** 系统基础配置 */
    @Autowired
    private TrainingConfig trainingConfig;

    /**
     * 访问首页，提示语
     */
    @RequestMapping("/")
    public String index()
    {
        return StringUtils.format("欢迎使用{}，当前版本：v{}。", trainingConfig.getName(), trainingConfig.getVersion());
    }
}
