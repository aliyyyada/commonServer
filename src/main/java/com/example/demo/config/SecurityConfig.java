package com.example.demo.config;

import com.example.demo.repository.AuthTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final AuthTokenRepository tokenRepository;

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth

                        // Публичные: логин/регистрация
                        .requestMatchers("/api/auth/**").permitAll()

                        // Публичная раздача файлов (обычно только GET)
                        .requestMatchers(HttpMethod.GET, "/uploads/**").permitAll()

                        // Админка
                        .requestMatchers("/api/admin/**").hasAuthority("ROLE_ADMIN")

                        // Инструктор
                        .requestMatchers("/api/instructor/**").hasAuthority("ROLE_INSTRUCTOR")

                        .requestMatchers("/api/client/**").hasAuthority("ROLE_STUDENT")

                        .anyRequest().authenticated()
                )
                .addFilterBefore(
                        new BearerTokenAuthFilter(tokenRepository),
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
