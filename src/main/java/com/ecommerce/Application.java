package com.ecommerce;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.ecommerce.mapper")
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        System.out.println("==================================");
        System.out.println("  电商分析平台启动成功！");
        System.out.println("  大屏地址: http://localhost:8080/index.html");
        System.out.println("==================================");
    }
}
