package com.corporate.training.common.exception.file;

import com.corporate.training.common.exception.base.BaseException;

/**
 * 文件信息异常类
 * 
 * @author 企业培训系统开发团队
 */
public class FileException extends BaseException
{
    private static final long serialVersionUID = 1L;

    public FileException(String code, Object[] args)
    {
        super("file", code, args, null);
    }

}
