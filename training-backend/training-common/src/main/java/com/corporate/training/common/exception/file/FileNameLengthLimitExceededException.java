package com.corporate.training.common.exception.file;

/**
 * 文件名称超长限制异常类
 * 
 * @author 企业培训系统开发团队
 */
public class FileNameLengthLimitExceededException extends FileException
{
    private static final long serialVersionUID = 1L;

    public FileNameLengthLimitExceededException(int defaultFileNameLength)
    {
        super("upload.filename.exceed.length", new Object[] { defaultFileNameLength });
    }
}
