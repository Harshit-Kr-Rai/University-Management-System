package com.university.service;

import com.university.exception.BusinessRuleException;
import com.university.exception.DuplicateEntityException;
import com.university.exception.EntityNotFoundException;
import com.university.model.Course;
import com.university.repository.CourseRepository;
import com.university.repository.DepartmentRepository;
import com.university.repository.EnrollmentRepository;
import com.university.repository.FacultyRepository;
import com.university.util.Validator;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class CourseService {
    private final CourseRepository courses;
    private final DepartmentRepository departments;
    private final FacultyRepository faculty;
    private final EnrollmentRepository enrollments;

    public CourseService(CourseRepository courses, DepartmentRepository departments,
                         FacultyRepository faculty, EnrollmentRepository enrollments) {
        this.courses = courses;
        this.departments = departments;
        this.faculty = faculty;
        this.enrollments = enrollments;
    }

    public Course add(String code, String title, int credits, String departmentId, int capacity) {
        String c = Validator.requireCode("Course code", code);
        if (courses.existsById(c)) throw new DuplicateEntityException("Course already exists: " + c);
        String dept = Validator.requireText("Department", departmentId).toUpperCase();
        if (!departments.existsById(dept)) throw new EntityNotFoundException("Department", dept);
        Validator.requireRange("Credits", credits, 1, 10);
        Validator.requireRange("Capacity", capacity, 1, 500);
        Course course = new Course(c, Validator.requireText("Title", title), credits, dept, null, capacity);
        courses.save(course);
        return course;
    }

    public Course get(String code) {
        return courses.findById(code.trim().toUpperCase())
                .orElseThrow(() -> new EntityNotFoundException("Course", code));
    }

    public Course assignFaculty(String courseCode, String facultyId) {
        Course c = get(courseCode);
        String fid = facultyId.trim().toUpperCase();
        if (!faculty.existsById(fid)) throw new EntityNotFoundException("Faculty", fid);
        c.setFacultyId(fid);
        courses.save(c);
        return c;
    }

    public Course updateCapacity(String courseCode, int capacity) {
        Course c = get(courseCode);
        Validator.requireRange("Capacity", capacity, 1, 500);
        int enrolled = enrollments.findByCourse(c.getCode()).size();
        if (capacity < enrolled) {
            throw new BusinessRuleException("Capacity cannot be lower than current enrolment (" + enrolled + ").");
        }
        c.setCapacity(capacity);
        courses.save(c);
        return c;
    }

    public void delete(String code) {
        Course c = get(code);
        if (!enrollments.findByCourse(c.getCode()).isEmpty()) {
            throw new BusinessRuleException("Course " + c.getCode() + " has enrolled students.");
        }
        courses.deleteById(c.getCode());
    }

    public List<Course> list() {
        return courses.findAll().stream().sorted(Comparator.comparing(Course::getCode))
                .collect(Collectors.toList());
    }

    public List<Course> listByDepartment(String departmentId) {
        return courses.findByDepartment(departmentId.trim().toUpperCase());
    }

    public int enrolledCount(String courseCode) {
        return enrollments.findByCourse(courseCode).size();
    }
}
