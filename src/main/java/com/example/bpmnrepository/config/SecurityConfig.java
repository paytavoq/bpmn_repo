package com.example.bpmnrepository.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // CSRF-Schutz aktiv lassen (standardmäßig geschützt)
                .authorizeHttpRequests(auth -> auth
                        // Öffentliche Bereiche, Assets und API-Endpunkte
                        .requestMatchers("/", "/public/**", "/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()
                        // Admin-Bereich nur für Benutzer mit der Rolle ROLE_EDITOR oder ROLE_ADMIN
                        .requestMatchers("/admin/**").hasAnyRole("EDITOR", "ADMIN")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/admin", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .permitAll()
                );

        return http.build();
    }
}