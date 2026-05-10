package com.corporate.training.common.exception.user;

/**
 * 用户错误最大次数异常类
 * 
 * @author 企业培训系统开发团队
 */
public class UserPasswordRetryLimitExceedException extends UserException
{
    private static final long serialVersionUID = 1L;

    public UserPasswordRetryLimitExceedException(int retryLimitCount, int lockTime)
    {
        super("user.password.retry.limit.exceed", new Object[] { retryLimitCount, lockTime });
    }
}
