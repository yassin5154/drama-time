
package com.dramatime.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET,
                                "/api/v1/health",
                                "/api/v1/productions",
                                "/api/v1/productions/**",
                                "/api/v1/people",
                                "/api/v1/people/**",
                                "/api/v1/genres",
                                "/api/v1/genres/**",
                                "/api/v1/networks",
                                "/api/v1/networks/**",
                                "/api/v1/productions/*/seasons",
                                "/api/v1/seasons/**",
                                "/api/v1/seasons/*/episodes",
                                "/api/v1/episodes/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
