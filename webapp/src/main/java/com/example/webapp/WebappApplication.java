package com.example.webapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

import cn.tripcrm.common.spring.CommonSpringConfiguration;

@SpringBootApplication
@Import(CommonSpringConfiguration.class)
public class WebappApplication {
  public static void main(String[] args) {
    SpringApplication.run(WebappApplication.class, args);
  }
}
