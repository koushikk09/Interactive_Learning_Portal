package com.interactive_learning_portal.backend.config;

import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetailsService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();

        // Public endpoints should bypass token parsing completely.
        if (isPublicPath(path)) {

            filterChain.doFilter(request, response);
            return;
        }
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            String token = authHeader.substring(7);
            String email;
            try {
                email = jwtUtil.extractEmail(token);
            } catch (JwtException | IllegalArgumentException ex) {
                // Invalid/expired token => let Spring Security return unauthorized for protected endpoints.
                SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }

            // authenticate only if not already authenticated
            if (email != null &&
                    SecurityContextHolder.getContext().getAuthentication() == null) {

                UserDetails userDetails =
                        userDetailsService.loadUserByUsername(email);

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );

                SecurityContextHolder
                        .getContext()
                        .setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean isPublicPath(String path) {
        return path.equals("/api/auth/login")
                || path.equals("/api/auth/register/student")
                || path.equals("/api/auth/register/teacher")
                || path.equals("/api/auth/register/admin")
                || path.startsWith("/api/auth/verify-email")
                || path.equals("/api/auth/forgot-password")
                || path.equals("/api/auth/reset-password")
                || path.startsWith("/api/admin/teacher/action")
                || path.equals("/api/student/subjects")
                || path.equals("/api/student/topics")
                || path.equals("/api/student/chapters")
                || path.startsWith("/api/tests")
                || path.startsWith("/api/student/tests")
                || path.startsWith("/api/attempts")
                || path.startsWith("/api/student/attempts")
                || path.startsWith("/api/questions")
                || path.startsWith("/api/teacher/questions");
    }
}
