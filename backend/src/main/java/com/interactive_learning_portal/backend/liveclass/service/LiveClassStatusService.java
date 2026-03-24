/**
 * Author: B Tejaswini
 * Description: Contains business logic for liveclass features.
 */

package com.interactive_learning_portal.backend.liveclass.service;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
// Feature: Liveclass module component
public class LiveClassStatusService {

// Section: Fields and dependencies

    private final JdbcTemplate jdbcTemplate;

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: JdbcTemplate jdbcTemplate
 * Output: Instance of class
 */
    public LiveClassStatusService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long classId
 * Output: boolean
 */
    public boolean isCompleted(Long classId) {
        String status = resolveStatus(classId);
        return status != null && "COMPLETED".equalsIgnoreCase(status);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long classId
 * Output: String
 */
    private String resolveStatus(Long classId) {
        String byId = queryStatus("SELECT status FROM live_classes WHERE id = ?", classId);
        if (byId != null) {
            return byId;
        }

        return queryStatus("SELECT status FROM live_classes WHERE class_id = ?", classId);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: String sql, Long classId
 * Output: String
 */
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


