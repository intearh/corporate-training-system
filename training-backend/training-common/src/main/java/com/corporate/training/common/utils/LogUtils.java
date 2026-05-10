package com.corporate.training.common.utils;

/**
 * 处理并记录日志文件
 * 
 * @author 企业培训系统开发团队
 */
public class LogUtils
{
    public static String getBlock(Object msg)
    {
        if (msg == null)
        {
            msg = "";
        }
        return "[" + msg.toString() + "]";
    }
}
