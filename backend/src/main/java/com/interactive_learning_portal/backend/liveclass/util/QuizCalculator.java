package com.interactive_learning_portal.backend.liveclass.util;

import com.interactive_learning_portal.backend.liveclass.entity.QuizOption;
import com.interactive_learning_portal.backend.liveclass.entity.QuizQuestion;

import java.util.List;

public class QuizCalculator {

    private QuizCalculator() {
        // Prevent instantiation
    }

    /**
     * Calculates score based on selected options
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


