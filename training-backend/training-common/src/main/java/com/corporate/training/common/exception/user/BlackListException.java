package com.corporate.training.common.exception.user;

/**
 * 黑名单IP异常类
 * 
 * @author 企业培训系统开发团队
 */
public class BlackListException extends UserException
{
    private static final long serialVersionUID = 1L;

    public BlackListException()
    {
        super("login.blocked", null);
    }
}
