package com.interactive_learning_portal.backend.testgeneration.service;

import org.springframework.stereotype.Service;

@Service
public class EvaluationService {

    public int normalizeScore(Integer score) {
        return score == null ? 0 : Math.max(score, 0);
    }
}
