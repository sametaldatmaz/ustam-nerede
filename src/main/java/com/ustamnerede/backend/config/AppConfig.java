package com.ustamnerede.backend.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
@EnableConfigurationProperties(AppProperties.class)
public class AppConfig {

    /** "Şu an" bilgisi tek yerden gelir; testlerde sabit saat verilebilir. */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
