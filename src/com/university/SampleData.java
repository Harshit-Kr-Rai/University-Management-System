package com.university;

import com.university.model.Faculty;
import com.university.model.Student;

/** Loads a small demo data set (only into an empty database). */
public final class SampleData {
    private SampleData() { }

    public static boolean load(AppContext ctx) {
        if (ctx.departmentRepo.count() > 0 || ctx.studentRepo.count() > 0) return false;

        ctx.departments.add("CSE", "Computer Science & Engineering", "Dr. Anita Rao");
        ctx.departments.add("ECE", "Electronics & Communication", "Dr. Vikram Sen");
        ctx.departments.add("MATH", "Mathematics", "Dr. Leela Iyer");

        Faculty f1 = ctx.faculty.hire("Dr. Anita Rao", "anita.rao@uni.edu", "9000000001", "CSE", "Professor");
        Faculty f2 = ctx.faculty.hire("Dr. Vikram Sen", "vikram.sen@uni.edu", "9000000002", "ECE", "Associate Professor");
        Faculty f3 = ctx.faculty.hire("Dr. Leela Iyer", "leela.iyer@uni.edu", "9000000003", "MATH", "Professor");

        ctx.courses.add("CS101", "Introduction to Programming", 4, "CSE", 3);
        ctx.courses.add("CS201", "Data Structures", 4, "CSE", 30);
        ctx.courses.add("EC101", "Basic Electronics", 3, "ECE", 30);
        ctx.courses.add("MA101", "Calculus I", 3, "MATH", 40);
        ctx.courses.assignFaculty("CS101", f1.getId());
        ctx.courses.assignFaculty("CS201", f1.getId());
        ctx.courses.assignFaculty("EC101", f2.getId());
        ctx.courses.assignFaculty("MA101", f3.getId());

        Student a = ctx.students.register("Aarav Sharma", "aarav@student.uni.edu", "9111111111", "CSE", 2024);
        Student b = ctx.students.register("Diya Patel", "diya@student.uni.edu", "9222222222", "CSE", 2024);
        Student c = ctx.students.register("Rohan Das", "rohan@student.uni.edu", "9333333333", "ECE", 2023);
        Student d = ctx.students.register("Meera Nair", "meera@student.uni.edu", "9444444444", "MATH", 2025);

        ctx.enrollments.enroll(a.getId(), "CS101");
        ctx.enrollments.enroll(a.getId(), "MA101");
        ctx.enrollments.enroll(b.getId(), "CS101");
        ctx.enrollments.enroll(b.getId(), "CS201");
        ctx.enrollments.enroll(c.getId(), "EC101");
        ctx.enrollments.enroll(c.getId(), "MA101");
        ctx.enrollments.enroll(d.getId(), "MA101");

        ctx.enrollments.recordMarks(a.getId(), "CS101", 92);
        ctx.enrollments.recordMarks(a.getId(), "MA101", 78);
        ctx.enrollments.recordMarks(b.getId(), "CS101", 85);
        ctx.enrollments.recordMarks(b.getId(), "CS201", 74);
        ctx.enrollments.recordMarks(c.getId(), "EC101", 66);
        return true;
    }
}
