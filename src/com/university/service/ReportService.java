package com.university.service;

import com.university.model.Course;
import com.university.model.Student;
import com.university.repository.CourseRepository;
import com.university.repository.DepartmentRepository;
import com.university.repository.EnrollmentRepository;
import com.university.repository.FacultyRepository;
import com.university.repository.StudentRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

public class ReportService {
    /** One row of the leaderboard. */
    public static final class Ranking {
        public final Student student;
        public final double gpa;
        Ranking(Student student, double gpa) { this.student = student; this.gpa = gpa; }
    }

    private final DepartmentRepository departments;
    private final StudentRepository students;
    private final FacultyRepository faculty;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final EnrollmentService enrollmentService;

    public ReportService(DepartmentRepository departments, StudentRepository students,
                         FacultyRepository faculty, CourseRepository courses,
                         EnrollmentRepository enrollments, EnrollmentService enrollmentService) {
        this.departments = departments;
        this.students = students;
        this.faculty = faculty;
        this.courses = courses;
        this.enrollments = enrollments;
        this.enrollmentService = enrollmentService;
    }

    public Map<String, Integer> summary() {
        Map<String, Integer> m = new LinkedHashMap<>();
        m.put("Departments", departments.count());
        m.put("Students", students.count());
        m.put("Faculty", faculty.count());
        m.put("Courses", courses.count());
        m.put("Enrollments", enrollments.count());
        return m;
    }

    public List<Ranking> topStudents(int limit) {
        List<Ranking> out = new ArrayList<>();
        for (Student s : students.findAll()) {
            OptionalDouble g = enrollmentService.gpa(s.getId());
            if (g.isPresent()) out.add(new Ranking(s, g.getAsDouble()));
        }
        out.sort(Comparator.comparingDouble((Ranking r) -> r.gpa).reversed());
        return out.size() > limit ? new ArrayList<>(out.subList(0, limit)) : out;
    }

    /** Course code -> "enrolled/capacity" */
    public Map<String, String> courseOccupancy() {
        Map<String, String> m = new LinkedHashMap<>();
        courses.findAll().stream().sorted(Comparator.comparing(Course::getCode)).forEach(c ->
                m.put(c.getCode(), enrollments.findByCourse(c.getCode()).size() + "/" + c.getCapacity()));
        return m;
    }

    /** Department code -> student count */
    public Map<String, Integer> studentsPerDepartment() {
        Map<String, Integer> m = new LinkedHashMap<>();
        departments.findAll().forEach(d -> m.put(d.getCode(), students.findByDepartment(d.getCode()).size()));
        return m;
    }
}
