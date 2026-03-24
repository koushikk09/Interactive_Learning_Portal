/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Contains business logic for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.service;

import org.springframework.stereotype.Service;

@Service
public class EvaluationService {

    // Purpose: Handles the normalizeScore operation for this feature.
    // Inputs: Integer score
    // Output: int
    public int normalizeScore(Integer score) {
        return score == null ? 0 : Math.max(score, 0);
    }
}
