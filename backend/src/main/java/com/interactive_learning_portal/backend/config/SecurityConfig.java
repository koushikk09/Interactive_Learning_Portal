package com.interactive_learning_portal.backend.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth

                        // allow CORS preflight
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        //  public auth APIs
                        .requestMatchers("/api/auth/**").permitAll()

                        // allow email approval links
                        .requestMatchers("/api/admin/teacher/action").permitAll()

                        // public catalog APIs used by test generation
                        .requestMatchers(
                                "/api/student/subjects",
                                "/api/student/topics",
                                "/api/student/chapters"
                        ).permitAll()

                        // public test-generation APIs (practice/custom/attempt/question flows)
                        .requestMatchers(
                                "/api/tests/**",
                                "/api/student/tests/**",
                                "/api/attempts/**",
                                "/api/student/attempts/**",
                                "/api/questions/**",
                                "/api/teacher/questions/**"
                        ).permitAll()

                        // everything else requires login
                        .anyRequest().authenticated()
                )

                .addFilterBefore(jwtFilter,
                        UsernamePasswordAuthenticationFilter.class)

                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
