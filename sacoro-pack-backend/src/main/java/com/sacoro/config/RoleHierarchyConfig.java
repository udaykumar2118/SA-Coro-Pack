package com.sacoro.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;

@Configuration
public class RoleHierarchyConfig {

    @Bean
    public RoleHierarchy roleHierarchy() {

        RoleHierarchyImpl hierarchy = new RoleHierarchyImpl();

        String roles =
                "ROLE_ADMIN > ROLE_SUPERVISOR \n" +
                "ROLE_SUPERVISOR > ROLE_OPERATOR";

        hierarchy.setHierarchy(roles);
        return hierarchy;
    }
}