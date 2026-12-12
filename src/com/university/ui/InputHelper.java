package com.university.ui;

import java.util.Scanner;

/** Small wrapper around Scanner that re-prompts on bad numeric input. */
public class InputHelper {
    private final Scanner in;

    public InputHelper(Scanner in) { this.in = in; }

    public String text(String prompt) {
        System.out.print(prompt + ": ");
        return in.hasNextLine() ? in.nextLine().trim() : "";
    }

    public int integer(String prompt) {
        while (true) {
            String s = text(prompt);
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a whole number.");
            }
        }
    }

    public double decimal(String prompt) {
        while (true) {
            String s = text(prompt);
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a number.");
            }
        }
    }

    public boolean confirm(String prompt) {
        return text(prompt + " (y/n)").equalsIgnoreCase("y");
    }
}
