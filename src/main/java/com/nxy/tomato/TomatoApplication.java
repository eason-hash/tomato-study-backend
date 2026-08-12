package com.nxy.tomato;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.nxy.tomato.mapper")
public class TomatoApplication {
    public static void main(String[] args) {
        SpringApplication.run(TomatoApplication.class, args);
        System.out.println("====== 后端启动成功 ======");
        System.out.println("番茄钟接口: http://localhost:8080/api/tasks");
        System.out.println("AI 写作接口: http://localhost:8080/api/topics");
    }
}