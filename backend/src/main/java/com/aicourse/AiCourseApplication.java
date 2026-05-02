package com.aicourse;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.aicourse.mapper")
public class AiCourseApplication {
    public static void main(String[] args) {
        SpringApplication.run(AiCourseApplication.class, args);
    }
}
