package com.corporate.training.common.exception.user;

/**
 * 用户不存在异常类
 * 
 * @author 企业培训系统开发团队
 */
public class UserNotExistsException extends UserException
{
    private static final long serialVersionUID = 1L;

    public UserNotExistsException()
    {
        super("user.not.exists", null);
    }
}
