package com.buglab;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.buglab.mapper")
public class BugLabApplication {

    public static void main(String[] args) {
        SpringApplication.run(BugLabApplication.class, args);
        System.out.println("====================================");
        System.out.println("   BugLab Backend Started!");
        System.out.println("   http://localhost:8080/api");
        System.out.println("====================================");
    }

}
