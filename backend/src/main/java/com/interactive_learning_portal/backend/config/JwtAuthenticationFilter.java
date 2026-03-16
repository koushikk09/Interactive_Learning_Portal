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

    public JwtAuthenticationFilter(JwtUtil jwtUtil,
                                   CustomUserDetailsService userDetailsService,
                                   UserRepository userRepo) {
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

        String path = request.getServletPath();

        if (isPublicPath(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            String token = authHeader.substring(7);

            try {

                // validate token
                if (!jwtUtil.validateToken(token)) {
                    throw new RuntimeException("Invalid token");
                }

                Long userId = jwtUtil.extractUserId(token);
                String sessionId = jwtUtil.extractSessionId(token);

                System.out.println("TOKEN SESSION = " + sessionId);

                if (userId != null &&
                        SecurityContextHolder.getContext().getAuthentication() == null) {

                    UserDetails userDetails =
                            userDetailsService.loadUserByUserId(userId);

                    CustomUserDetails customUser =
                            (CustomUserDetails) userDetails;

                    Long dbUserId = customUser.getId();

                    User dbUser =
                            userRepo.findById(dbUserId).orElse(null);

                    System.out.println("DB SESSION = " +
                            (dbUser != null ? dbUser.getActiveSessionId() : "NULL"));

                    if (dbUser == null ||
                            dbUser.getActiveSessionId() == null ||
                            !sessionId.equals(dbUser.getActiveSessionId())) {

                        throw new RuntimeException("Session mismatch");
                    }

                    // idle timeout check
                    if (dbUser.getLastActivityTime() != null &&
                            dbUser.getLastActivityTime()
                                    .isBefore(LocalDateTime.now().minusMinutes(30))) {

                        throw new RuntimeException("Session expired");
                    }

                    // update last activity
                    dbUser.setLastActivityTime(LocalDateTime.now());
                    userRepo.save(dbUser);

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

                    SecurityContextHolder.getContext()
                            .setAuthentication(authToken);
                }

            } catch (Exception ex) {

                ex.printStackTrace();

                SecurityContextHolder.clearContext();

                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Session expired"
                );

                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getServletPath();

        return isPublicPath(path);
    }

    private boolean isPublicPath(String path) {

<<<<<<< HEAD
        return
                path.equals("/api/auth/register/student")
                        || path.equals("/api/auth/register/teacher")
                        || path.equals("/api/auth/register/admin")
                        || path.startsWith("/api/auth/verify-email")
                        || path.equals("/api/auth/forgot-password")
                        || path.equals("/api/auth/reset-password")
                        || path.startsWith("/api/admin/teacher/action")
                        || path.equals("/api/student/subjects")
                        || path.equals("/api/student/topics")
                        || path.equals("/api/student/chapters")
                        || path.startsWith("/api/student/chapters/")
                        || path.startsWith("/api/student/tests")
                        || path.startsWith("/api/student/attempts")
                        || path.startsWith("/api/questions")
                        || path.equals("/api/subjects")
                        || path.startsWith("/api/subjects/")
                        || path.equals("/api/courses")
                        || path.startsWith("/api/courses/")
                        ||path.startsWith("/api/courses/subjects/")
                        ||path.startsWith("/api/courses/course-types/")
                        || path.equals("/api/files")
                        || path.startsWith("/api/files/")
                        || path.equals("/api/exams")
                        || path.startsWith("/api/exams/")
                        || path.equals("/api/coursetypes")
                        || path.equals("/api/exams")
                        || path.equals("/api/topics")
                        || path.startsWith("/api/topics/")
                        || path.startsWith("/api/topics/subject/")
                        || path.equals("/api/chapters")
                        ||path.equals("/api/hierarchy")
                        ||path.startsWith("/api/hierarchy/")
                        ||path.startsWith("/api/hierarchy/exam")
                        ||path.equals("/api/combos")
                        || path.startsWith("/api/combos/")
                        ||path.equals("/api/worksheets")
                        ||path.startsWith("/api/worksheets/")
                        || path.startsWith("/api/chapters/")
                        ||path.equals("/api/videos")
                        ||path.startsWith("/api/videos/")
                        ||path.startsWith("/api/videos/chapter/")
                        || path.equals("/api/worksheets")
                        || path.startsWith("/api/worksheets/chapter/")
                        || path.startsWith("/api/teacher/question/symbols/")
                        ||path.startsWith("/api/teacher/question/number/")
                        ||path.startsWith("/api/doubts/files/download/");

=======
        return path.startsWith("/api/auth")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/error")
                || path.equals("/api/auth/register/student")
                || path.equals("/api/auth/register/teacher")
                || path.equals("/api/auth/register/admin")
                || path.startsWith("/api/auth/verify-email")
                || path.equals("/api/auth/login")
                || path.equals("/api/auth/forgot-password")
                || path.equals("/api/auth/reset-password")
                || path.startsWith("/api/admin/teacher/action")
                || path.equals("/api/student/subjects")
                || path.equals("/api/student/topics")
                || path.equals("/api/student/chapters")
                || path.startsWith("/api/student/chapters/")
                || path.startsWith("/api/student/tests")
                || path.startsWith("/api/student/attempts")
                || path.startsWith("/api/questions")
                || path.equals("/api/subjects")
                || path.startsWith("/api/subjects/")
                || path.equals("/api/courses")
                || path.startsWith("/api/courses/")
                || path.startsWith("/api/courses/subjects/")
                || path.startsWith("/api/courses/course-types/")
                || path.equals("/api/files")
                || path.startsWith("/api/files/")
                || path.equals("/api/exams")
                || path.startsWith("/api/exams/")
                || path.equals("/api/coursetypes")
                || path.equals("/api/topics")
                || path.startsWith("/api/topics/")
                || path.startsWith("/api/topics/subject/")
                || path.equals("/api/chapters")
                || path.equals("/api/hierarchy")
                || path.startsWith("/api/hierarchy/")
                || path.startsWith("/api/hierarchy/exam")
                || path.equals("/api/combos")
                || path.startsWith("/api/combos/")
                || path.equals("/api/worksheets")
                || path.startsWith("/api/worksheets/")
                || path.startsWith("/api/chapters/")
                || path.equals("/api/videos")
                || path.startsWith("/api/videos/")
                || path.startsWith("/api/videos/chapter/")
                || path.startsWith("/api/worksheets/chapter/")
                || path.startsWith("/api/teacher/question/symbols/")
                || path.startsWith("/api/live-classes/")
                || path.startsWith("/api/teacher/live-classes/")
                || path.startsWith("/api/student/live-classes/")
                || path.startsWith("/api/livekit/")
                || path.startsWith("/api/teacher/livekit/")
                || path.startsWith("/api/student/livekit/")
                || path.startsWith("/api/polls/")
                || path.startsWith("/api/student/attendance/")
                || path.startsWith("/api/teacher/attendance/")
                || path.startsWith("/api/teacher/quizzes/")
                || path.startsWith("/api/student/quizzes/");
>>>>>>> ccf9f57502c6dbea175afaae167565ac125ecf9a
    }
}