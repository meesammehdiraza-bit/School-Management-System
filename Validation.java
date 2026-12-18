package com.schoolmanagement.service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

final class Validation {
    private Validation() { }

    static String required(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required.");
        return value.trim();
    }

    static String optional(String value) {
        return value == null ? "" : value.trim();
    }

    static void validEmail(String email) {
        if (email != null && !email.isBlank() && !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
    }

    static void validDate(String date) {
        try { LocalDate.parse(required(date, "Attendance date")); }
        catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Date must use YYYY-MM-DD format (for example, 2026-12-15).");
        }
    }
}
