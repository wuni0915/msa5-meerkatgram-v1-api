package com.meerkatgram.v1;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan //application.yml에 적어 둔 설정 값을 자바 객체의 필드에 자동으로 채워 넣어 주는 어노테이션
//우리앱에서 쓰겠다라는 활성화 등록
public class Msa5MeerkatgramV1ApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(Msa5MeerkatgramV1ApiApplication.class, args);
    }

}
