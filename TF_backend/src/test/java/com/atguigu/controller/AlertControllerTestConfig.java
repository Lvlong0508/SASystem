package com.atguigu.controller;

import com.atguigu.service.AlertService;
import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@Configuration
@EnableWebMvc
public class AlertControllerTestConfig {

    @Bean
    public AlertController alertController() {
        return new AlertController();
    }

    @Bean
    public AlertService alertService() {
        return Mockito.mock(AlertService.class);
    }
}
