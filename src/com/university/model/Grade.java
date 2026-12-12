package com.university.model;

/** Converts numeric marks (0-100) into letter grades and 4.0-scale grade points. */
public final class Grade {
    private Grade() { }

    public static String letter(double marks) {
        if (marks >= 90) return "A";
        if (marks >= 80) return "B";
        if (marks >= 70) return "C";
        if (marks >= 60) return "D";
        return "F";
    }

    public static double points(double marks) {
        if (marks >= 90) return 4.0;
        if (marks >= 80) return 3.0;
        if (marks >= 70) return 2.0;
        if (marks >= 60) return 1.0;
        return 0.0;
    }
}
