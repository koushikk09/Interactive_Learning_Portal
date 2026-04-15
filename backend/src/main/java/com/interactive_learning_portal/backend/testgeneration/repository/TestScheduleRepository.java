package com.interactive_learning_portal.backend.testgeneration.repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

@Repository
public class TestScheduleRepository {

    private final JdbcTemplate jdbcTemplate;

    public TestScheduleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<TestScheduleWindow> findByTestId(Long testId) {
        try {
            return jdbcTemplate.query(
                    "SELECT starts_at, ends_at FROM tests WHERE id = ?",
                    rs -> {
                        if (!rs.next()) return Optional.empty();

                        Timestamp start = rs.getTimestamp("starts_at");
                        Timestamp end = rs.getTimestamp("ends_at");

                        if (start == null || end == null) return Optional.empty();

                        return Optional.of(
                                new TestScheduleWindow(
                                        start.toLocalDateTime(),
                                        end.toLocalDateTime()
                                )
                        );
                    },
                    testId
            );
        } catch (DataAccessException ex) {
            throw missingScheduleColumns(ex);
        }
    }

    public void saveSchedule(Long testId, LocalDateTime startTime, LocalDateTime endTime) {
        try {
            jdbcTemplate.update(
                    "UPDATE tests SET starts_at = ?, ends_at = ? WHERE id = ?",
                    Timestamp.valueOf(startTime),
                    Timestamp.valueOf(endTime),
                    testId
            );
        } catch (DataAccessException ex) {
            throw missingScheduleColumns(ex);
        }
    }

    public void clearSchedule(Long testId) {
        try {
            jdbcTemplate.update(
                    "UPDATE tests SET starts_at = NULL, ends_at = NULL WHERE id = ?",
                    testId
            );
        } catch (DataAccessException ex) {
            throw missingScheduleColumns(ex);
        }
    }

    private ResponseStatusException missingScheduleColumns(DataAccessException ex) {
        return new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "tests.starts_at and tests.ends_at columns are required for instructor scheduled tests",
                ex
        );
    }

    public record TestScheduleWindow(LocalDateTime startTime, LocalDateTime endTime) {}
}