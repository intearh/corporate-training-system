package com.corporate.training.common.exception.user;

/**
 * 验证码失效异常类
 * 
 * @author 企业培训系统开发团队
 */
public class CaptchaExpireException extends UserException
{
    private static final long serialVersionUID = 1L;

    public CaptchaExpireException()
    {
        super("user.jcaptcha.expire", null);
    }
}
