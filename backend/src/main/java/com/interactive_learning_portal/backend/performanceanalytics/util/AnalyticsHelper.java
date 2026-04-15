package com.interactive_learning_portal.backend.performanceanalytics.util;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

@Component
public class AnalyticsHelper {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

    public String weekLabel(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }
        return "Week of " + dateTime.toLocalDate();
    }

    public double percentage(int attended, int total) {
        if (total <= 0) {
            return 0.0;
        }
        return Math.round((attended * 100.0 / total) * 10.0) / 10.0;
    }

    public String scheduledLabel(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }

        LocalDateTime now = LocalDateTime.now();
        long days = ChronoUnit.DAYS.between(now.toLocalDate(), dateTime.toLocalDate());
        String time = dateTime.format(TIME_FORMAT);

        if (days == 0) {
            return "Today, " + time;
        }
        if (days == 1) {
            return "Tomorrow, " + time;
        }
        if (days == -1) {
            return "Yesterday, " + time;
        }
        return dateTime.toLocalDate() + ", " + time;
    }

    public String initials(String name) {
        if (name == null || name.isBlank()) {
            return "U";
        }

        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.ENGLISH);
        }
        return (firstChar(parts[0]) + firstChar(parts[parts.length - 1])).toUpperCase(Locale.ENGLISH);
    }

    public String avatarColor(String name) {
        if (name == null || name.isBlank()) {
            return "bg-slate-500";
        }

        String[] palette = {
                "bg-blue-500",
                "bg-emerald-500",
                "bg-amber-500",
                "bg-rose-500",
                "bg-violet-500",
                "bg-cyan-500"
        };
        int index = Math.abs(name.trim().toLowerCase(Locale.ENGLISH).hashCode()) % palette.length;
        return palette[index];
    }

    public String monthAbbr(int month) {
        if (month < 1 || month > 12) {
            return "";
        }
        return java.time.Month.of(month).getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
    }

    public String timeAgo(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }

        LocalDateTime now = LocalDateTime.now();
        long minutes = ChronoUnit.MINUTES.between(dateTime, now);
        if (minutes < 60) {
            return Math.max(minutes, 1) + "m ago";
        }

        long hours = ChronoUnit.HOURS.between(dateTime, now);
        if (hours < 24) {
            return hours + "h ago";
        }

        long days = ChronoUnit.DAYS.between(dateTime.toLocalDate(), now.toLocalDate());
        return days + "d ago";
    }

    private String firstChar(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.substring(0, 1);
    }
}
