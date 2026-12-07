package com.xxgc.mall;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * 乡味集·家乡特色产品交易平台启动类。
 *
 * @author 秦建业
 */
@SpringBootApplication(scanBasePackages = "com.xxgc.mall")
@EnableCaching
public class MallApplication {

    public static void main(String[] args) {
        SpringApplication.run(MallApplication.class, args);
    }
}
