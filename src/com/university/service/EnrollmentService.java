package com.university.service;

import com.university.exception.BusinessRuleException;
import com.university.exception.DuplicateEntityException;
import com.university.exception.EntityNotFoundException;
import com.university.model.Course;
import com.university.model.Enrollment;
import com.university.model.Grade;
import com.university.repository.CourseRepository;
import com.university.repository.EnrollmentRepository;
import com.university.repository.StudentRepository;
import com.university.util.Validator;

import java.util.Comparator;
import java.util.List;
import java.util.OptionalDouble;
import java.util.stream.Collectors;

public class EnrollmentService {
    private final EnrollmentRepository enrollments;
    private final StudentRepository students;
    private final CourseRepository courses;

    public EnrollmentService(EnrollmentRepository enrollments, StudentRepository students,
                             CourseRepository courses) {
        this.enrollments = enrollments;
        this.students = students;
        this.courses = courses;
    }

    public Enrollment enroll(String studentId, String courseCode) {
        String sid = studentId.trim().toUpperCase();
        String cc = courseCode.trim().toUpperCase();
        if (!students.existsById(sid)) throw new EntityNotFoundException("Student", sid);
        Course course = courses.findById(cc).orElseThrow(() -> new EntityNotFoundException("Course", cc));
        if (enrollments.existsById(Enrollment.makeId(sid, cc))) {
            throw new DuplicateEntityException(sid + " is already enrolled in " + cc);
        }
        if (enrollments.findByCourse(cc).size() >= course.getCapacity()) {
            throw new BusinessRuleException("Course " + cc + " is full (capacity " + course.getCapacity() + ").");
        }
        Enrollment e = new Enrollment(sid, cc, null);
        enrollments.save(e);
        return e;
    }

    public void drop(String studentId, String courseCode) {
        String id = Enrollment.makeId(studentId.trim().toUpperCase(), courseCode.trim().toUpperCase());
        if (!enrollments.deleteById(id)) throw new EntityNotFoundException("Enrollment", id);
    }

    public Enrollment recordMarks(String studentId, String courseCode, double marks) {
        String id = Enrollment.makeId(studentId.trim().toUpperCase(), courseCode.trim().toUpperCase());
        Enrollment e = enrollments.findById(id).orElseThrow(() -> new EntityNotFoundException("Enrollment", id));
        e.setMarks(Validator.requireMarks(marks));
        enrollments.save(e);
        return e;
    }

    public List<Enrollment> transcript(String studentId) {
        String sid = studentId.trim().toUpperCase();
        if (!students.existsById(sid)) throw new EntityNotFoundException("Student", sid);
        return enrollments.findByStudent(sid).stream()
                .sorted(Comparator.comparing(Enrollment::getCourseCode)).collect(Collectors.toList());
    }

    public List<Enrollment> roster(String courseCode) {
        String cc = courseCode.trim().toUpperCase();
        if (!courses.existsById(cc)) throw new EntityNotFoundException("Course", cc);
        return enrollments.findByCourse(cc).stream()
                .sorted(Comparator.comparing(Enrollment::getStudentId)).collect(Collectors.toList());
    }

    /** Credit-weighted GPA on a 4.0 scale over graded courses; empty if nothing is graded yet. */
    public OptionalDouble gpa(String studentId) {
        double points = 0;
        int credits = 0;
        for (Enrollment e : enrollments.findByStudent(studentId.trim().toUpperCase())) {
            if (!e.isGraded()) continue;
            int cr = courses.findById(e.getCourseCode()).map(Course::getCredits).orElse(0);
            points += Grade.points(e.getMarks()) * cr;
            credits += cr;
        }
        return credits == 0 ? OptionalDouble.empty() : OptionalDouble.of(points / credits);
    }
}
