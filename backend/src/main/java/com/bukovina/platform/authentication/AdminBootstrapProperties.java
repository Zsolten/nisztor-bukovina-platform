package com.bukovina.platform.authentication;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "admin.authentication.bootstrap")
public record AdminBootstrapProperties(boolean enabled, String email, String password) {}
