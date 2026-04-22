package com.johnjob.admin.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(JohnJobAdminProperties.class)
public class AdminBeansConfig {
}
