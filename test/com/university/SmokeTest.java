package com.university;

import com.university.exception.BusinessRuleException;
import com.university.exception.DuplicateEntityException;
import com.university.exception.EntityNotFoundException;
import com.university.exception.ValidationException;
import com.university.util.CsvUtil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

/** Dependency-free self test. Run with scripts/test.sh (exit code 1 on failure). */
public class SmokeTest {
    private static int passed = 0;

    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("ums-test");
        try {
            csvRoundTrip();
            businessRules(dir);
            persistence(dir);
            System.out.println("\nAll " + passed + " checks passed.");
        } catch (AssertionError e) {
            System.out.println("\nFAILED: " + e.getMessage());
            System.exit(1);
        } finally {
            try (Stream<Path> w = Files.walk(dir)) {
                w.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }
    }

    private static void csvRoundTrip() {
        String[] original = {"a,b", "back\\slash", "line1\nline2", "", "plain"};
        String[] back = CsvUtil.split(CsvUtil.join(original));
        check(java.util.Arrays.equals(original, back), "CSV escape/unescape round trip");
    }

    private static void businessRules(Path dir) {
        AppContext ctx = new AppContext(dir);
        check(SampleData.load(ctx), "sample data loads into empty db");
        check(!SampleData.load(ctx), "sample data refuses non-empty db");
        check(ctx.studentRepo.count() == 4, "4 students loaded");

        expect(DuplicateEntityException.class, () -> ctx.enrollments.enroll("S0001", "CS101"), "duplicate enrollment rejected");
        // CS101 capacity is 3 and already has S0001 + S0002
        ctx.enrollments.enroll("S0003", "CS101");
        expect(BusinessRuleException.class, () -> ctx.enrollments.enroll("S0004", "CS101"), "full course rejected");
        expect(EntityNotFoundException.class, () -> ctx.enrollments.enroll("S9999", "CS201"), "unknown student rejected");
        expect(ValidationException.class, () -> ctx.students.register("X", "bad-email", "1", "CSE", 2024), "bad email rejected");
        expect(DuplicateEntityException.class, () -> ctx.students.register("X", "aarav@student.uni.edu", "1", "CSE", 2024), "duplicate email rejected");
        expect(BusinessRuleException.class, () -> ctx.departments.delete("CSE"), "non-empty department can't be deleted");
        expect(ValidationException.class, () -> ctx.enrollments.recordMarks("S0001", "CS101", 140), "marks > 100 rejected");

        double gpa = ctx.enrollments.gpa("S0001").getAsDouble();   // 4cr*4.0 + 3cr*2.0 over 7cr
        check(Math.abs(gpa - (16.0 + 6.0) / 7.0) < 1e-9, "GPA is credit weighted");

        ctx.students.delete("S0004");
        check(ctx.enrollmentRepo.findByStudent("S0004").isEmpty(), "deleting student cascades to enrollments");
        ctx.faculty.remove("F0001");
        check(ctx.courses.get("CS101").getFacultyId() == null, "removing faculty unassigns courses");
    }

    private static void persistence(Path dir) {
        AppContext reloaded = new AppContext(dir);   // fresh objects, same files
        check(reloaded.studentRepo.count() == 3, "students survive restart (after delete)");
        check(reloaded.enrollments.transcript("S0001").size() == 2, "enrollments survive restart");
        check(reloaded.courses.get("CS101").getFacultyId() == null, "null faculty survives restart");
        check(reloaded.enrollmentRepo.findById("S0001:CS101").get().getMarks() == 92.0, "marks survive restart");
        check(reloaded.students.register("New Kid", "new@student.uni.edu", "1", "ECE", 2025).getId().equals("S0004"),
                "ids continue from highest remaining after restart");
    }

    private static void expect(Class<? extends RuntimeException> type, Runnable r, String label) {
        try {
            r.run();
        } catch (RuntimeException e) {
            check(type.isInstance(e), label + " (got " + e.getClass().getSimpleName() + ")");
            return;
        }
        throw new AssertionError(label + " (no exception thrown)");
    }

    private static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
        passed++;
        System.out.println("  ok  " + label);
    }
}
