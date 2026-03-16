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
<<<<<<< HEAD
 
 
=======

>>>>>>> ccf9f57502c6dbea175afaae167565ac125ecf9a
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth
<<<<<<< HEAD
=======

                        // allow preflight
>>>>>>> ccf9f57502c6dbea175afaae167565ac125ecf9a
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // auth APIs
                        .requestMatchers("/api/auth/**").permitAll()

                        .requestMatchers("/api/admin/teacher/action").permitAll()

                        .requestMatchers(
                                "/api/student/subjects",
                                "/api/student/topics",
                                "/api/student/chapters"
                        ).permitAll()

                        .requestMatchers(
                                "/api/student/tests/**",
                                "/api/student/attempts/**"
                        ).permitAll()

                        // swagger
                        .requestMatchers("/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger-ui.html").permitAll()

                        // public APIs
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

                        // live classes
                        .requestMatchers("/api/live-classes/**").permitAll()
                        .requestMatchers("/api/teacher/live-classes/**").permitAll()
                        .requestMatchers("/api/student/live-classes/**").permitAll()

                        // livekit
                        .requestMatchers("/api/livekit/**").permitAll()
                        .requestMatchers("/api/teacher/livekit/**").permitAll()
                        .requestMatchers("/api/student/livekit/**").permitAll()

                        // polls & attendance
                        .requestMatchers("/api/polls/**").permitAll()
                        .requestMatchers("/api/v1/attendance/**").permitAll()
                        .requestMatchers("/api/student/attendance/**").permitAll()
                        .requestMatchers("/api/teacher/attendance/**").permitAll()

                        // quizzes
                        .requestMatchers("/api/teacher/quizzes/**").permitAll()
                        .requestMatchers("/api/student/quizzes/**").permitAll()

                        // authenticated APIs
                        .requestMatchers("/api/doubts/**").authenticated()
                        .requestMatchers("/api/feedback/**").authenticated()
                        .requestMatchers("/api/notes/**").authenticated()

                        // teacher test APIs
                        .requestMatchers("/api/teacher/questions/**").permitAll()
                        .requestMatchers("/api/teacher/tests/**").permitAll()

                        .anyRequest().authenticated()
                )

                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)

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

    @Bean
    public org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource() {

        org.springframework.web.cors.CorsConfiguration configuration =
                new org.springframework.web.cors.CorsConfiguration();
 
        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toList());

        configuration.setAllowedOrigins(origins);
<<<<<<< HEAD
        configuration.setAllowedOriginPatterns(java.util.List.of("*"));
 
=======
        configuration.setAllowedOriginPatterns(List.of("*"));

>>>>>>> ccf9f57502c6dbea175afaae167565ac125ecf9a
        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );
 
        configuration.setAllowedHeaders(
                List.of("*")
        );
 
        configuration.setAllowCredentials(true);
 
        org.springframework.web.cors.UrlBasedCorsConfigurationSource source =
                new org.springframework.web.cors.UrlBasedCorsConfigurationSource();
 
        source.registerCorsConfiguration("/**", configuration);
 
        return source;
    }
}