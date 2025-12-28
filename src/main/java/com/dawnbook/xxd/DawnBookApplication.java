package com.dawnbook.xxd;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.dawnbook.xxd.mapper")
public class DawnBookApplication {

    public static void main(String[] args) {
        SpringApplication.run(DawnBookApplication.class, args);
    }

}
