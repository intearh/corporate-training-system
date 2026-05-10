package com.corporate.training.common.exception.user;

/**
 * 验证码错误异常类
 * 
 * @author 企业培训系统开发团队
 */
public class CaptchaException extends UserException
{
    private static final long serialVersionUID = 1L;

    public CaptchaException()
    {
        super("user.jcaptcha.error", null);
    }
}
