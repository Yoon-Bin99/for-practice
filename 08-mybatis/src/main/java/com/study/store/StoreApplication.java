package com.study.store;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 가상의 편의점 점포관리 API.
 * 실행 후 http/practice.http 의 요청으로 직접 호출해 볼 수 있다.
 */
@SpringBootApplication
public class StoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(StoreApplication.class, args);
    }
}
