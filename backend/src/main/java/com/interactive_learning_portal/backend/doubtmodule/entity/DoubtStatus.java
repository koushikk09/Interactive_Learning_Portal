package com.interactive_learning_portal.backend.doubtmodule.entity;

public enum DoubtStatus {
    OPEN,        // No teacher response yet
    RESPONDED,   // Teacher has replied at least once
    RESOLVED     // Student marked it as resolved
}