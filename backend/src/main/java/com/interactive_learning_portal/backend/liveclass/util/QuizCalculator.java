/**
 * Author: B Tejaswini
 * Description: Utility helpers for liveclass module.
 */

package com.interactive_learning_portal.backend.liveclass.util;

import com.interactive_learning_portal.backend.liveclass.entity.QuizOption;
import com.interactive_learning_portal.backend.liveclass.entity.QuizQuestion;

import java.util.List;

// Feature: Liveclass module component
public class QuizCalculator {

// Section: Fields and dependencies

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: None
 * Output: Instance of class
 */
    private QuizCalculator() {
        // Prevent instantiation
    }

    /**
     * Calculates score based on selected options
     */
/**
 * Purpose: Performs utility operation for liveclass feature.
 * Inputs: List<QuizQuestion> questions, List<QuizOption> selectedOptions
 * Output: int
 */
    public static int calculateScore(
            List<QuizQuestion> questions,
            List<QuizOption> selectedOptions
    ) {
        int score = 0;

        for (QuizOption option : selectedOptions) {
            if (Boolean.TRUE.equals(option.getIsCorrect())) {
                for (QuizQuestion question : questions) {
                    if (question.getQuestionId()
                            .equals(option.getQuestionId())) {
                        score += question.getMarks();
                        break;
                    }
                }
            }
        }
        return score;
    }
}


