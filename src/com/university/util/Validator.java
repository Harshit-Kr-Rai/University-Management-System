package com.university.util;

import com.university.exception.ValidationException;

import java.util.regex.Pattern;

/** Central place for input validation rules. */
public final class Validator {
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern CODE = Pattern.compile("^[A-Z0-9_-]{2,12}$");

    private Validator() { }

    public static String requireText(String field, String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(field + " must not be empty.");
        }
        return value.trim();
    }

    public static String requireEmail(String value) {
        String v = requireText("Email", value);
        if (!EMAIL.matcher(v).matches()) throw new ValidationException("Invalid email: " + v);
        return v.toLowerCase();
    }

    /** Codes are normalised to upper case and limited to letters, digits, '_' and '-'. */
    public static String requireCode(String field, String value) {
        String v = requireText(field, value).toUpperCase();
        if (!CODE.matcher(v).matches()) {
            throw new ValidationException(field + " must be 2-12 chars: letters, digits, '-' or '_'.");
        }
        return v;
    }

    public static int requireRange(String field, int value, int min, int max) {
        if (value < min || value > max) {
            throw new ValidationException(field + " must be between " + min + " and " + max + ".");
        }
        return value;
    }

    public static double requireMarks(double marks) {
        if (marks < 0 || marks > 100) throw new ValidationException("Marks must be between 0 and 100.");
        return marks;
    }
}
