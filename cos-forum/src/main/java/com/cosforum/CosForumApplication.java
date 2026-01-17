package com.cosforum;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.cosforum.mapper")
public class    CosForumApplication {

    public static void main(String[] args) {
        SpringApplication.run(CosForumApplication.class, args);
    }
}
