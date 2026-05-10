package com.corporate.training.common.enums;

/**
 * 限流类型
 *
 * @author 企业培训系统开发团队
 */

public enum LimitType
{
    /**
     * 默认策略全局限流
     */
    DEFAULT,

    /**
     * 根据请求者IP进行限流
     */
    IP
}
