package com.corporate.training.common.exception.user;

/**
 * 用户密码不正确或不符合规范异常类
 * 
 * @author 企业培训系统开发团队
 */
public class UserPasswordNotMatchException extends UserException
{
    private static final long serialVersionUID = 1L;

    public UserPasswordNotMatchException()
    {
        super("user.password.not.match", null);
    }
}
