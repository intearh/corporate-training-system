package com.corporate.training;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * 企业培训管理系统启动程序
 */
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
public class TrainingBackendApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(TrainingBackendApplication.class, args);
        System.out.println("启动成功");
    }
}
