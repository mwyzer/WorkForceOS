package com.workforceos.authentication;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.workforceos.organization.TenantContextFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private static final String ADMIN = "ADMIN";
    private static final String HR = "HR";
    private static final String MANAGER = "MANAGER";
    private static final String SUPERVISOR = "SUPERVISOR";
    private static final String[] STAFF = {ADMIN, HR, MANAGER, SUPERVISOR};

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, BearerTokenFilter bearerTokenFilter,
            TenantContextFilter tenantContextFilter,
            @Value("${spring.security.enabled:true}") boolean securityEnabled) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> {
                    if (securityEnabled) {
                        auth.requestMatchers("/api/v1/auth/**", "/api/v1/health", "/api/v1/openapi.yaml", "/actuator/**").permitAll()
                                // System internals: admin only.
                                .requestMatchers("/api/v1/events/**").hasRole(ADMIN)
                                // Employee master data: HR administers, leadership may read.
                                .requestMatchers(HttpMethod.GET, "/api/v1/employees/**", "/api/v1/departments/**").hasAnyRole(STAFF)
                                .requestMatchers("/api/v1/employees/**", "/api/v1/departments/**").hasAnyRole(ADMIN, HR)
                                // Oversight and reporting.
                                .requestMatchers("/api/v1/audit-logs/**").hasAnyRole(ADMIN, HR, MANAGER)
                                .requestMatchers("/api/v1/reports/**", "/api/v1/analytics/**", "/api/v1/risk/**",
                                        "/api/v1/dashboard/**", "/api/v1/approvals/**").hasAnyRole(STAFF)
                                // Decisions on workforce requests.
                                .requestMatchers(HttpMethod.POST, "/api/v1/*/{id}/approve", "/api/v1/*/{id}/reject").hasAnyRole(STAFF)
                                // Scheduling changes.
                                .requestMatchers(HttpMethod.GET, "/api/v1/rosters/*/auto-schedule").hasAnyRole(ADMIN, MANAGER, SUPERVISOR)
                                .requestMatchers(HttpMethod.GET, "/api/v1/rosters/**", "/api/v1/shifts/**").authenticated()
                                .requestMatchers("/api/v1/rosters/**", "/api/v1/shifts/**").hasAnyRole(ADMIN, MANAGER, SUPERVISOR)
                                .anyRequest().authenticated();
                    } else {
                        auth.anyRequest().permitAll();
                    }
                })
                .exceptionHandling(exceptions -> exceptions.authenticationEntryPoint(
                        (request, response, exception) -> response.sendError(401, "Authentication required"))
                        .accessDeniedHandler((request, response, exception) -> {
                            response.setStatus(403);
                            response.setContentType("application/json");
                            response.getWriter().write("{\"status\":403,\"error\":\"Forbidden\",\"message\":\"Insufficient role\"}");
                        }))
                .addFilterBefore(bearerTokenFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(tenantContextFilter, BearerTokenFilter.class);
        return http.build();
    }
}
