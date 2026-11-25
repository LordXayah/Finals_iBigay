package com.ibigay.validation;

import com.ibigay.model.ItemCondition;
import com.ibigay.model.Role;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class InputValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^(\\+?63|0)9\\d{9}$");
    private static final List<String> RESTRICTED_KEYWORDS = List.of(
            "weapon", "knife", "gun", "ammunition", "explosive", "drug", "narcotic",
            "alcohol", "tobacco", "vape", "counterfeit", "stolen", "perishable"
    );

    public String requireNonBlank(String value, String fieldName, int minLen, int maxLen) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        String trimmed = value.trim();
        if (trimmed.length() < minLen || trimmed.length() > maxLen) {
            throw new IllegalArgumentException(
                    fieldName + " must be between " + minLen + " and " + maxLen + " characters."
            );
        }
        return trimmed;
    }

    public String validateEmail(String email) {
        String clean = requireNonBlank(email, "Email address", 5, 150).toLowerCase(Locale.ROOT);
        if (!EMAIL_PATTERN.matcher(clean).matches()) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        return clean;
    }

    public String validatePhone(String phone) {
        String clean = requireNonBlank(phone, "Phone number", 10, 15).replaceAll("[\\s-]", "");
        if (!PHONE_PATTERN.matcher(clean).matches()) {
            throw new IllegalArgumentException("Phone number must be a valid Philippine mobile number (e.g., 09171234567).");
        }
        return clean;
    }

    public String validatePassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 64) {
            throw new IllegalArgumentException("Password must be between 8 and 64 characters.");
        }
        boolean hasLetter = password.chars().anyMatch(Character::isLetter);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        if (!hasLetter || !hasDigit) {
            throw new IllegalArgumentException("Password must contain at least one letter and one number.");
        }
        return password;
    }

    public Role validateRegistrableRole(String roleInput) {
        String clean = requireNonBlank(roleInput, "Role", 3, 20).toUpperCase(Locale.ROOT);
        Role role;
        try {
            role = Role.valueOf(clean);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unsupported role. Allowed roles: DONOR, REQUESTER, ORG_PARTNER.");
        }
        if (role == Role.ADMIN) {
            throw new IllegalArgumentException("Administrator accounts cannot be self-registered.");
        }
        return role;
    }

    public ItemCondition validateCondition(String conditionInput) {
        String clean = requireNonBlank(conditionInput, "Item condition", 3, 20).toUpperCase(Locale.ROOT);
        try {
            return ItemCondition.valueOf(clean);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid condition. Use NEW, LIKE_NEW, GOOD, or FAIR.");
        }
    }

    public double validateEstimatedValue(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0.0 || value > 500_000.0) {
            throw new IllegalArgumentException("Estimated item value must be between 0.00 and 500,000.00.");
        }
        return Math.round(value * 100.0) / 100.0;
    }

    public int validateRatingScore(int score) {
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("Rating score must be an integer between 1 and 5.");
        }
        return score;
    }

    public String validateIsoDate(String dateStr, String fieldName) {
        String clean = requireNonBlank(dateStr, fieldName, 10, 10);
        try {
            return LocalDate.parse(clean).toString();
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " must follow YYYY-MM-DD format.");
        }
    }

    public String detectModerationFlag(String title, String description) {
        String combined = (title + " " + description).toLowerCase(Locale.ROOT);
        for (String keyword : RESTRICTED_KEYWORDS) {
            if (combined.contains(keyword)) {
                return "Automated moderation flag: restricted keyword detected ('" + keyword + "').";
            }
        }
        return null;
    }
}