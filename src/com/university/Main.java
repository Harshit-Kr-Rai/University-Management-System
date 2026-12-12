package com.university;

import com.university.exception.UniversityException;
import com.university.ui.ConsoleUI;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

/**
 * Entry point. Usage: java -cp out com.university.Main [dataDirectory]
 * The data directory defaults to ./data and is created on first save.
 */
public class Main {
    public static void main(String[] args) {
        Path dataDir = Paths.get(args.length > 0 ? args[0] : "data");
        try (Scanner scanner = new Scanner(System.in)) {
            AppContext ctx = new AppContext(dataDir);
            new ConsoleUI(ctx, scanner).run();
        } catch (UniversityException e) {
            System.err.println("Fatal error: " + e.getMessage());
            System.exit(1);
        }
    }
}
