package com.interactive_learning_portal.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.beans.factory.annotation.Value;

import jakarta.servlet.http.HttpServletResponse;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    @Value("${cors.allowed-origins:http://localhost:4200,http://localhost:3000,http://localhost:5173}")
    private String allowedOrigins;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) ->
                                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized"))
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Forbidden"))
                )
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // WebSocket endpoint — must be permitAll for WS upgrade handshake
                        .requestMatchers("/ws/**").permitAll()

                        // Auth endpoints
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/register/**",
                                "/api/auth/verify-email",
                                "/api/auth/forgot-password",
                                "/api/auth/reset-password",
                                "/api/auth/me"
                        ).permitAll()

                        // Zego token + config — called from live room before JWT may be ready
                        .requestMatchers("/api/zego/**").permitAll()

                        .requestMatchers("/api/admin/teacher/action").permitAll()
                        .requestMatchers(
                                "/api/student/subjects",
                                "/api/student/topics",
                                "/api/student/chapters"
                        ).permitAll()
                        .requestMatchers("/swagger-ui/**", "v3/api-docs/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/api/subjects/**").permitAll()
                        .requestMatchers("/api/exams/**").permitAll()
                        .requestMatchers("/api/courses/**").permitAll()
                        .requestMatchers("/api/course-types/**").permitAll()
                        .requestMatchers("/api/topics/**").permitAll()
                        .requestMatchers("/api/chapters/**").permitAll()
                        .requestMatchers("/api/combos/**").permitAll()
                        .requestMatchers("/api/hierarchy/**").permitAll()
                        .requestMatchers("/api/videos/**").permitAll()
                        .requestMatchers("/api/bookmarks/**").permitAll()
                        .requestMatchers("/api/worksheets/**").permitAll()
                        .requestMatchers("/api/files/**").permitAll()

                        // Live class endpoints — require authentication
                        .requestMatchers("/api/live-classes/**").authenticated()
                        .requestMatchers("/api/teacher/live-classes/**").hasAuthority("TEACHER")
                        .requestMatchers("/api/student/live-classes/**").hasAuthority("STUDENT")

                        // Polls
                        .requestMatchers("/api/polls/**").authenticated()
                        .requestMatchers("/api/teacher/polls/**").hasAuthority("TEACHER")
                        .requestMatchers("/api/student/polls/**").hasAuthority("STUDENT")

                        // Attendance
                        .requestMatchers("/api/v1/attendance/**").authenticated()
                        .requestMatchers("/api/student/attendance/**").hasAuthority("STUDENT")
                        .requestMatchers("/api/teacher/attendance/**").hasAuthority("TEACHER")

                        .requestMatchers("/api/payments/webhook").permitAll()

                        // Authenticated endpoints
                        .requestMatchers("/api/doubts/**").authenticated()
                        .requestMatchers("/api/analytics/**").authenticated()
                        .requestMatchers("/api/analytics/student/**").authenticated()
                        .requestMatchers("/api/analytics/parent/**").hasAuthority("PARENT")
                        .requestMatchers("/api/feedback/**").authenticated()
                        .requestMatchers("/api/notes/**").authenticated()
                        .requestMatchers("/api/admin/questions/**").authenticated()
                        .requestMatchers("/api/teacher/sme/**").authenticated()
                        .requestMatchers("/api/student/tests/**").hasAuthority("STUDENT")
                        .requestMatchers("/api/student/attempts/**").hasAuthority("STUDENT")
                        .requestMatchers("/api/teacher/questions/**").authenticated()
                        .requestMatchers("/api/teacher/tests/**").authenticated()
                        .requestMatchers("/api/profile/me").authenticated()
                        .requestMatchers("/api/auth/change-password").authenticated()
                        .requestMatchers("/api/parent/**").hasAuthority("PARENT")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(8);
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource() {
        org.springframework.web.cors.CorsConfiguration configuration =
                new org.springframework.web.cors.CorsConfiguration();

        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toList());
        configuration.setAllowedOrigins(origins);

        configuration.setAllowedMethods(
                java.util.List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
        );
        configuration.setAllowedHeaders(java.util.List.of("*"));
        configuration.setExposedHeaders(java.util.List.of(
                "Content-Range",
                "Accept-Ranges",
                "Content-Length",
                "Content-Type"
        ));
        configuration.setAllowCredentials(true);

        org.springframework.web.cors.UrlBasedCorsConfigurationSource source =
                new org.springframework.web.cors.UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
