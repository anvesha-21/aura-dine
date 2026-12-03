package com.auradine.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/** Spring IoC container configuration: scans the service layer for @Service beans. */
@Configuration
@ComponentScan(basePackages = "com.auradine.service")
public class AppConfig {
}
