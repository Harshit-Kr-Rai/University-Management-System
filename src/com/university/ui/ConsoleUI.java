package com.university.ui;

import com.university.AppContext;
import com.university.SampleData;
import com.university.exception.UniversityException;
import com.university.model.Course;
import com.university.model.Enrollment;
import com.university.model.Faculty;
import com.university.model.Student;
import com.university.service.ReportService;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Scanner;

/** Text-menu front end. Contains no business logic: it only talks to services. */
public class ConsoleUI {
    private final AppContext ctx;
    private final InputHelper in;

    public ConsoleUI(AppContext ctx, Scanner scanner) {
        this.ctx = ctx;
        this.in = new InputHelper(scanner);
    }

    public void run() {
        System.out.println("=====================================");
        System.out.println("   UNIVERSITY MANAGEMENT SYSTEM");
        System.out.println("=====================================");
        while (true) {
            System.out.println("\nMAIN MENU");
            System.out.println(" 1. Departments");
            System.out.println(" 2. Students");
            System.out.println(" 3. Faculty");
            System.out.println(" 4. Courses");
            System.out.println(" 5. Enrollment & Grades");
            System.out.println(" 6. Reports");
            System.out.println(" 7. Load sample data");
            System.out.println(" 0. Exit");
            int choice = in.integer("Choose");
            if (choice == 0) {
                System.out.println("Goodbye! All data has been saved.");
                return;
            }
            safely(() -> {
                switch (choice) {
                    case 1: departmentMenu(); break;
                    case 2: studentMenu(); break;
                    case 3: facultyMenu(); break;
                    case 4: courseMenu(); break;
                    case 5: enrollmentMenu(); break;
                    case 6: reportMenu(); break;
                    case 7:
                        System.out.println(SampleData.load(ctx) ? "Sample data loaded."
                                : "Sample data only loads into an empty database.");
                        break;
                    default: System.out.println("Invalid choice.");
                }
            });
        }
    }

    /** Runs an action and reports domain errors without crashing the app. */
    private void safely(Runnable action) {
        try {
            action.run();
        } catch (UniversityException e) {
            System.out.println("  ! " + e.getMessage());
        }
    }

    // ---------------- Departments ----------------
    private void departmentMenu() {
        while (true) {
            System.out.println("\nDEPARTMENTS: 1.Add 2.List 3.Update 4.Delete 0.Back");
            int c = in.integer("Choose");
            if (c == 0) return;
            safely(() -> {
                switch (c) {
                    case 1:
                        ctx.departments.add(in.text("Code (e.g. CSE)"), in.text("Name"), in.text("Head of department"));
                        System.out.println("  Department added.");
                        break;
                    case 2: {
                        List<String[]> rows = new ArrayList<>();
                        ctx.departments.list().forEach(d ->
                                rows.add(new String[]{d.getCode(), d.getName(), d.getHeadName()}));
                        TablePrinter.print(new String[]{"Code", "Name", "Head"}, rows);
                        break;
                    }
                    case 3:
                        ctx.departments.update(in.text("Code"), in.text("New name (blank = keep)"),
                                in.text("New head (blank = keep)"));
                        System.out.println("  Department updated.");
                        break;
                    case 4: {
                        String code = in.text("Code");
                        if (in.confirm("Delete department " + code + "?")) {
                            ctx.departments.delete(code);
                            System.out.println("  Department deleted.");
                        }
                        break;
                    }
                    default: System.out.println("Invalid choice.");
                }
            });
        }
    }

    // ---------------- Students ----------------
    private void studentMenu() {
        while (true) {
            System.out.println("\nSTUDENTS: 1.Register 2.List 3.Search 4.View 5.Update 6.Delete 7.By department 0.Back");
            int c = in.integer("Choose");
            if (c == 0) return;
            safely(() -> {
                switch (c) {
                    case 1: {
                        String name = in.text("Name");
                        String email = in.text("Email");
                        String phone = in.text("Phone");
                        String dept = in.text("Department code");
                        int year = in.integer("Admission year (e.g. " + Year.now().getValue() + ")");
                        Student s = ctx.students.register(name, email, phone, dept, year);
                        System.out.println("  Registered with ID " + s.getId());
                        break;
                    }
                    case 2: printStudents(ctx.students.list()); break;
                    case 3: printStudents(ctx.students.search(in.text("Name / ID / email contains"))); break;
                    case 4: {
                        Student s = ctx.students.get(in.text("Student ID"));
                        System.out.println("  ID: " + s.getId() + "\n  Name: " + s.getName()
                                + "\n  Email: " + s.getEmail() + "\n  Phone: " + s.getPhone()
                                + "\n  Department: " + s.getDepartmentId()
                                + "\n  Admission year: " + s.getAdmissionYear());
                        break;
                    }
                    case 5:
                        ctx.students.update(in.text("Student ID"), in.text("New name (blank = keep)"),
                                in.text("New email (blank = keep)"), in.text("New phone (blank = keep)"),
                                in.text("New department (blank = keep)"));
                        System.out.println("  Student updated.");
                        break;
                    case 6: {
                        String id = in.text("Student ID");
                        if (in.confirm("Delete " + id + " and all their enrollments?")) {
                            ctx.students.delete(id);
                            System.out.println("  Student deleted.");
                        }
                        break;
                    }
                    case 7: printStudents(ctx.students.listByDepartment(in.text("Department code"))); break;
                    default: System.out.println("Invalid choice.");
                }
            });
        }
    }

    private void printStudents(List<Student> list) {
        List<String[]> rows = new ArrayList<>();
        for (Student s : list) {
            rows.add(new String[]{s.getId(), s.getName(), s.getEmail(), s.getDepartmentId(),
                    String.valueOf(s.getAdmissionYear())});
        }
        TablePrinter.print(new String[]{"ID", "Name", "Email", "Dept", "Year"}, rows);
    }

    // ---------------- Faculty ----------------
    private void facultyMenu() {
        while (true) {
            System.out.println("\nFACULTY: 1.Hire 2.List 3.Courses taught 4.Remove 0.Back");
            int c = in.integer("Choose");
            if (c == 0) return;
            safely(() -> {
                switch (c) {
                    case 1: {
                        Faculty f = ctx.faculty.hire(in.text("Name"), in.text("Email"), in.text("Phone"),
                                in.text("Department code"), in.text("Designation"));
                        System.out.println("  Hired with ID " + f.getId());
                        break;
                    }
                    case 2: {
                        List<String[]> rows = new ArrayList<>();
                        for (Faculty f : ctx.faculty.list()) {
                            rows.add(new String[]{f.getId(), f.getName(), f.getEmail(),
                                    f.getDepartmentId(), f.getDesignation()});
                        }
                        TablePrinter.print(new String[]{"ID", "Name", "Email", "Dept", "Designation"}, rows);
                        break;
                    }
                    case 3: printCourses(ctx.faculty.coursesTaught(in.text("Faculty ID"))); break;
                    case 4: {
                        String id = in.text("Faculty ID");
                        if (in.confirm("Remove " + id + "? Their courses become unassigned")) {
                            ctx.faculty.remove(id);
                            System.out.println("  Faculty removed.");
                        }
                        break;
                    }
                    default: System.out.println("Invalid choice.");
                }
            });
        }
    }

    // ---------------- Courses ----------------
    private void courseMenu() {
        while (true) {
            System.out.println("\nCOURSES: 1.Add 2.List 3.By department 4.Assign faculty 5.Change capacity 6.Delete 0.Back");
            int c = in.integer("Choose");
            if (c == 0) return;
            safely(() -> {
                switch (c) {
                    case 1:
                        ctx.courses.add(in.text("Code (e.g. CS101)"), in.text("Title"), in.integer("Credits"),
                                in.text("Department code"), in.integer("Capacity"));
                        System.out.println("  Course added.");
                        break;
                    case 2: printCourses(ctx.courses.list()); break;
                    case 3: printCourses(ctx.courses.listByDepartment(in.text("Department code"))); break;
                    case 4:
                        ctx.courses.assignFaculty(in.text("Course code"), in.text("Faculty ID"));
                        System.out.println("  Faculty assigned.");
                        break;
                    case 5:
                        ctx.courses.updateCapacity(in.text("Course code"), in.integer("New capacity"));
                        System.out.println("  Capacity updated.");
                        break;
                    case 6: {
                        String code = in.text("Course code");
                        if (in.confirm("Delete course " + code + "?")) {
                            ctx.courses.delete(code);
                            System.out.println("  Course deleted.");
                        }
                        break;
                    }
                    default: System.out.println("Invalid choice.");
                }
            });
        }
    }

    private void printCourses(List<Course> list) {
        List<String[]> rows = new ArrayList<>();
        for (Course c : list) {
            rows.add(new String[]{c.getCode(), c.getTitle(), String.valueOf(c.getCredits()),
                    c.getDepartmentId(), c.getFacultyId() == null ? "-" : c.getFacultyId(),
                    ctx.courses.enrolledCount(c.getCode()) + "/" + c.getCapacity()});
        }
        TablePrinter.print(new String[]{"Code", "Title", "Credits", "Dept", "Faculty", "Seats"}, rows);
    }

    // ---------------- Enrollment & grades ----------------
    private void enrollmentMenu() {
        while (true) {
            System.out.println("\nENROLLMENT: 1.Enroll 2.Drop 3.Record marks 4.Transcript 5.Course roster 0.Back");
            int c = in.integer("Choose");
            if (c == 0) return;
            safely(() -> {
                switch (c) {
                    case 1:
                        ctx.enrollments.enroll(in.text("Student ID"), in.text("Course code"));
                        System.out.println("  Enrolled.");
                        break;
                    case 2:
                        ctx.enrollments.drop(in.text("Student ID"), in.text("Course code"));
                        System.out.println("  Dropped.");
                        break;
                    case 3: {
                        String sid = in.text("Student ID");
                        String cc = in.text("Course code");
                        Enrollment e = ctx.enrollments.recordMarks(sid, cc, in.decimal("Marks (0-100)"));
                        System.out.println("  Saved. Grade: " + e.getGrade());
                        break;
                    }
                    case 4: {
                        String sid = in.text("Student ID");
                        List<String[]> rows = new ArrayList<>();
                        for (Enrollment e : ctx.enrollments.transcript(sid)) {
                            Course course = ctx.courses.get(e.getCourseCode());
                            rows.add(new String[]{e.getCourseCode(), course.getTitle(),
                                    String.valueOf(course.getCredits()),
                                    e.isGraded() ? String.valueOf(e.getMarks()) : "-", e.getGrade()});
                        }
                        TablePrinter.print(new String[]{"Course", "Title", "Credits", "Marks", "Grade"}, rows);
                        OptionalDouble gpa = ctx.enrollments.gpa(sid);
                        System.out.println("  GPA: " + (gpa.isPresent() ? String.format("%.2f", gpa.getAsDouble()) : "n/a"));
                        break;
                    }
                    case 5: {
                        List<String[]> rows = new ArrayList<>();
                        for (Enrollment e : ctx.enrollments.roster(in.text("Course code"))) {
                            Student s = ctx.students.get(e.getStudentId());
                            rows.add(new String[]{s.getId(), s.getName(),
                                    e.isGraded() ? String.valueOf(e.getMarks()) : "-", e.getGrade()});
                        }
                        TablePrinter.print(new String[]{"ID", "Name", "Marks", "Grade"}, rows);
                        break;
                    }
                    default: System.out.println("Invalid choice.");
                }
            });
        }
    }

    // ---------------- Reports ----------------
    private void reportMenu() {
        System.out.println("\nREPORTS: 1.Summary 2.Top students 3.Course occupancy 4.Students per department 0.Back");
        int c = in.integer("Choose");
        switch (c) {
            case 1:
                ctx.reports.summary().forEach((k, v) -> System.out.printf("  %-12s %d%n", k, v));
                break;
            case 2: {
                List<String[]> rows = new ArrayList<>();
                int rank = 1;
                for (ReportService.Ranking r : ctx.reports.topStudents(5)) {
                    rows.add(new String[]{String.valueOf(rank++), r.student.getId(), r.student.getName(),
                            String.format("%.2f", r.gpa)});
                }
                TablePrinter.print(new String[]{"#", "ID", "Name", "GPA"}, rows);
                break;
            }
            case 3:
                for (Map.Entry<String, String> e : ctx.reports.courseOccupancy().entrySet()) {
                    System.out.printf("  %-8s %s%n", e.getKey(), e.getValue());
                }
                break;
            case 4:
                ctx.reports.studentsPerDepartment().forEach((k, v) -> System.out.printf("  %-8s %d%n", k, v));
                break;
            default: break;
        }
    }
}
