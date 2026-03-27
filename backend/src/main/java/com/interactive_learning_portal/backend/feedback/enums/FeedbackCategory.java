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
/**
 * Updated categories for new Parent Feedback structure
 */
public enum FeedbackCategory {

    // ───────────── APPLICATION (student + parent) ─────────────
    PAYMENT,
    COURSE_ISSUES,
    APPLICATION_FEEDBACK,

    // ───────────── PARENT NEW STRUCTURE ─────────────
    STUDENT_PERFORMANCE,
    COURSE,
    APPLICATION,
    OTHER
}