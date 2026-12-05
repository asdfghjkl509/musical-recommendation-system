package com.musical;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.musical.mapper")
public class MusicalApplication {
    public static void main(String[] args) {
        SpringApplication.run(MusicalApplication.class, args);
    }
}
