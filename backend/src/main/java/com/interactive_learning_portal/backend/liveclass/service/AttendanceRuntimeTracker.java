/**
 * Author: B Tejaswini
 * Description: Contains business logic for liveclass features.
 */

package com.interactive_learning_portal.backend.liveclass.service;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
// Feature: Liveclass module component
public class AttendanceRuntimeTracker {

// Section: Fields and dependencies

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: None
 * Output: ConcurrentMap<StudentClassKey, SessionState> states = new ConcurrentHashMap<>();
 */
    private final ConcurrentMap<StudentClassKey, SessionState> states = new ConcurrentHashMap<>();

/**
 * Purpose: Joins session.
 * Inputs: Long liveClassId, Long studentId, LocalDateTime now
 * Output: void
 */
    public void join(Long liveClassId, Long studentId, LocalDateTime now) {
        StudentClassKey key = new StudentClassKey(liveClassId, studentId);
        SessionState state = states.computeIfAbsent(key, ignored -> new SessionState());
        synchronized (state) {
            if (state.activeJoinedAt == null) {
                state.activeJoinedAt = now;
            }
        }
    }

/**
 * Purpose: Joins session with persisted accumulated seconds.
 * Inputs: Long liveClassId, Long studentId, LocalDateTime now, long accumulatedSeconds
 * Output: void
 */
    public void joinWithAccumulated(Long liveClassId, Long studentId, LocalDateTime now, long accumulatedSeconds) {
        StudentClassKey key = new StudentClassKey(liveClassId, studentId);
        SessionState state = states.computeIfAbsent(key, ignored -> new SessionState());
        synchronized (state) {
            if (state.activeJoinedAt == null) {
                state.accumulatedSeconds = Math.max(state.accumulatedSeconds, Math.max(accumulatedSeconds, 0L));
                state.activeJoinedAt = now;
            }
        }
    }

/**
 * Purpose: Leaves session.
 * Inputs: Long liveClassId, Long studentId, LocalDateTime now
 * Output: void
 */
    public void leave(Long liveClassId, Long studentId, LocalDateTime now) {
        StudentClassKey key = new StudentClassKey(liveClassId, studentId);
        SessionState state = states.computeIfAbsent(key, ignored -> new SessionState());
        synchronized (state) {
            if (state.activeJoinedAt != null) {
                state.accumulatedSeconds += secondsBetween(state.activeJoinedAt, now);
                state.activeJoinedAt = null;
            }
        }
    }

/**
 * Purpose: Handles seconds.
 * Inputs: Long liveClassId, Long studentId, LocalDateTime now
 * Output: long
 */
    public long totalSeconds(Long liveClassId, Long studentId, LocalDateTime now) {
        StudentClassKey key = new StudentClassKey(liveClassId, studentId);
        SessionState state = states.get(key);
        if (state == null) {
            return 0L;
        }
        synchronized (state) {
            long total = state.accumulatedSeconds;
            if (state.activeJoinedAt != null) {
                total += secondsBetween(state.activeJoinedAt, now);
            }
            return Math.max(total, 0L);
        }
    }

/**
 * Purpose: Checks active.
 * Inputs: Long liveClassId, Long studentId
 * Output: boolean
 */
    public boolean isActive(Long liveClassId, Long studentId) {
        StudentClassKey key = new StudentClassKey(liveClassId, studentId);
        SessionState state = states.get(key);
        if (state == null) {
            return false;
        }
        synchronized (state) {
            return state.activeJoinedAt != null;
        }
    }

/**
 * Purpose: Handles between.
 * Inputs: LocalDateTime start, LocalDateTime end
 * Output: long
 */
    private static long secondsBetween(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || end.isBefore(start)) {
            return 0L;
        }
        return Duration.between(start, end).getSeconds();
    }

    private static final class SessionState {
        private long accumulatedSeconds;
        private LocalDateTime activeJoinedAt;
    }

    private static final class StudentClassKey {
        private final Long liveClassId;
        private final Long studentId;

/**
 * Purpose: Handles class key.
 * Inputs: Long liveClassId, Long studentId
 * Output: private
 */
        private StudentClassKey(Long liveClassId, Long studentId) {
            this.liveClassId = liveClassId;
            this.studentId = studentId;
        }

/**
 * Purpose: Handles task.
 * Inputs: Object o
 * Output: boolean
 */
        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof StudentClassKey that)) {
                return false;
            }
            return Objects.equals(liveClassId, that.liveClassId)
                    && Objects.equals(studentId, that.studentId);
        }

/**
 * Purpose: Handles code.
 * Inputs: None
 * Output: int
 */
        @Override
        public int hashCode() {
            return Objects.hash(liveClassId, studentId);
        }
    }
}
