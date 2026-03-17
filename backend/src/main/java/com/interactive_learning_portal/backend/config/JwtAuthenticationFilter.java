package com.interactive_learning_portal.backend.config;

import java.io.IOException;
import java.time.LocalDateTime;

import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.authnotes.repository.UserRepository;
import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetailsService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;
    private final UserRepository userRepo;

    public JwtAuthenticationFilter(
            JwtUtil jwtUtil,
            CustomUserDetailsService userDetailsService,
            UserRepository userRepo
    ) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
        this.userRepo = userRepo;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // If token not present, continue (Spring Security will handle protected routes)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {

            // Validate JWT
            if (!jwtUtil.validateToken(token)) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
                return;
            }

            Long userId = jwtUtil.extractUserId(token);
            String sessionId = jwtUtil.extractSessionId(token);

            System.out.println("TOKEN SESSION = " + sessionId);

            if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                UserDetails userDetails = userDetailsService.loadUserByUserId(userId);
                CustomUserDetails customUser = (CustomUserDetails) userDetails;

                User dbUser = userRepo.findById(customUser.getId()).orElse(null);

                if (dbUser == null) {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "User not found");
                    return;
                }

//                System.out.println("DB SESSION = " + dbUser.getActiveSessionId());

                /*
                 ======================================================
                 SINGLE SESSION RESTRICTION (DISABLED FOR MULTI LOGIN)
                 ======================================================

                 This block prevents multiple logins for the same user.
                 Commented so multiple sessions from different devices
                 or browsers are allowed.

                if (dbUser.getActiveSessionId() == null ||
                        !sessionId.equals(dbUser.getActiveSessionId())) {

                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Session mismatch");
                    return;
                }
                */

                /*
                 =========================
                 IDLE SESSION TIMEOUT CHECK
                 =========================
                */
//                if (dbUser.getLastActivityTime() != null &&
//                        dbUser.getLastActivityTime()
//                                .isBefore(LocalDateTime.now().minusMinutes(30))) {
//
//                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Session expired");
//                    return;
//                }

                /*
                 OPTIONAL: update activity time
                 Commented to avoid DB write on every request
                */

                /*
                dbUser.setLastActivityTime(LocalDateTime.now());
                userRepo.save(dbUser);
                */

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                SecurityContextHolder.getContext().setAuthentication(authToken);
            }

        } catch (Exception ex) {

            ex.printStackTrace();

            SecurityContextHolder.clearContext();
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authentication failed");
            return;
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getServletPath();

        return
                path.equals("/api/auth/login")
                        || path.equals("/api/auth/register/student")
                        || path.equals("/api/auth/register/teacher")
                        || path.equals("/api/auth/register/admin")
                        || path.equals("/api/auth/forgot-password")
                        || path.equals("/api/auth/reset-password")
                        || path.equals("/api/auth/verify-email")
                        || path.startsWith("/swagger-ui")
                        || path.startsWith("/v3/api-docs")
                        || path.startsWith("/error");
    }
}