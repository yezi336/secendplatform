package com.cqut.secondhand;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 二手交易平台后端启动类：开启 MyBatis Mapper 扫描与声明式事务。
 */
@SpringBootApplication
@MapperScan("com.cqut.secondhand.mapper")
@EnableTransactionManagement
public class SecondhandTradeApplication {
    public static void main(String[] args) {
        SpringApplication.run(SecondhandTradeApplication.class, args);
    }
}