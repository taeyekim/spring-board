package com.springboard.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing // @CreateDate, @LastModifiedDate 동작 활성화 -> 시간 자동 관리 기능, 없을 시 Entity의 createdAt과 updatedAt이 자동으로 설정되지 않음.
public class BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }

}
