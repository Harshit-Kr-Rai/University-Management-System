package com.university.service;

import com.university.exception.BusinessRuleException;
import com.university.exception.DuplicateEntityException;
import com.university.exception.EntityNotFoundException;
import com.university.model.Department;
import com.university.repository.CourseRepository;
import com.university.repository.DepartmentRepository;
import com.university.repository.FacultyRepository;
import com.university.repository.StudentRepository;
import com.university.util.Validator;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class DepartmentService {
    private final DepartmentRepository departments;
    private final StudentRepository students;
    private final FacultyRepository faculty;
    private final CourseRepository courses;

    public DepartmentService(DepartmentRepository departments, StudentRepository students,
                             FacultyRepository faculty, CourseRepository courses) {
        this.departments = departments;
        this.students = students;
        this.faculty = faculty;
        this.courses = courses;
    }

    public Department add(String code, String name, String headName) {
        String c = Validator.requireCode("Department code", code);
        if (departments.existsById(c)) throw new DuplicateEntityException("Department already exists: " + c);
        Department d = new Department(c, Validator.requireText("Name", name),
                headName == null ? "" : headName.trim());
        departments.save(d);
        return d;
    }

    public Department get(String code) {
        return departments.findById(code.trim().toUpperCase())
                .orElseThrow(() -> new EntityNotFoundException("Department", code));
    }

    public Department update(String code, String name, String headName) {
        Department d = get(code);
        if (name != null && !name.trim().isEmpty()) d.setName(name.trim());
        if (headName != null && !headName.trim().isEmpty()) d.setHeadName(headName.trim());
        departments.save(d);
        return d;
    }

    public void delete(String code) {
        Department d = get(code);
        if (!students.findByDepartment(d.getCode()).isEmpty()
                || !faculty.findByDepartment(d.getCode()).isEmpty()
                || !courses.findByDepartment(d.getCode()).isEmpty()) {
            throw new BusinessRuleException(
                    "Department " + d.getCode() + " still has students, faculty or courses.");
        }
        departments.deleteById(d.getCode());
    }

    public List<Department> list() {
        return departments.findAll().stream()
                .sorted(Comparator.comparing(Department::getCode)).collect(Collectors.toList());
    }
}
