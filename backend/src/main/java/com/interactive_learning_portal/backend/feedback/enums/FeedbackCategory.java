package com.interactive_learning_portal.backend.feedback.enums;

/**
 * Sub-category for APPLICATION and PARENT feedback types.
 *
 * APPLICATION feedback categories:
 *   PAYMENT, COURSE_ISSUES, APPLICATION_FEEDBACK, OTHERS
 *
 * PARENT feedback categories:
 *   ATTENDANCE, PERFORMANCE, RESULTS, OTHERS
 *
 * TEST and COURSE feedback leave category null.
 */
public enum FeedbackCategory {

    // APPLICATION sub-categories
    PAYMENT,
    COURSE_ISSUES,
    APPLICATION_FEEDBACK,

    // PARENT sub-categories
    ATTENDANCE,
    PERFORMANCE,
    RESULTS,

    // Shared fallback
    OTHERS
}