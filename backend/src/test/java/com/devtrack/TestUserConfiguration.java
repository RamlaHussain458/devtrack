package com.devtrack;

import com.devtrack.common.CurrentUser;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration(proxyBeanMethods = false)
public class TestUserConfiguration {

    @Bean
    @Primary
    CurrentUser testCurrentUser() {
        return () -> 1L; // the demo user created by the local database migration
    }
}