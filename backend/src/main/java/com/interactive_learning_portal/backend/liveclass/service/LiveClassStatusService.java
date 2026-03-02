package com.interactive_learning_portal.backend.liveclass.service;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class LiveClassStatusService {

    private final JdbcTemplate jdbcTemplate;

    public LiveClassStatusService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean isCompleted(Long classId) {
        String status = resolveStatus(classId);
        return status != null && "COMPLETED".equalsIgnoreCase(status);
    }

    private String resolveStatus(Long classId) {
        String byId = queryStatus("SELECT status FROM live_classes WHERE id = ?", classId);
        if (byId != null) {
            return byId;
        }

        return queryStatus("SELECT status FROM live_classes WHERE class_id = ?", classId);
    }

    private String queryStatus(String sql, Long classId) {
        try {
            return jdbcTemplate.query(
                            sql,
                            (rs, rowNum) -> rs.getString("status"),
                            classId
                    )
                    .stream()
                    .findFirst()
                    .orElse(null);
        } catch (BadSqlGrammarException ex) {
            return null;
        } catch (DataAccessException ex) {
            return null;
        }
    }
}


