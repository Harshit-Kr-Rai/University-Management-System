package com.university.service;

import com.university.exception.DuplicateEntityException;
import com.university.exception.EntityNotFoundException;
import com.university.model.Course;
import com.university.model.Faculty;
import com.university.repository.CourseRepository;
import com.university.repository.DepartmentRepository;
import com.university.repository.FacultyRepository;
import com.university.util.IdGenerator;
import com.university.util.Validator;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class FacultyService {
    private final FacultyRepository faculty;
    private final DepartmentRepository departments;
    private final CourseRepository courses;

    public FacultyService(FacultyRepository faculty, DepartmentRepository departments,
                          CourseRepository courses) {
        this.faculty = faculty;
        this.departments = departments;
        this.courses = courses;
    }

    public Faculty hire(String name, String email, String phone, String departmentId, String designation) {
        String mail = Validator.requireEmail(email);
        if (faculty.findByEmail(mail).isPresent()) {
            throw new DuplicateEntityException("A faculty member with email " + mail + " already exists.");
        }
        String dept = Validator.requireText("Department", departmentId).toUpperCase();
        if (!departments.existsById(dept)) throw new EntityNotFoundException("Department", dept);
        String id = IdGenerator.next("F", 4,
                faculty.findAll().stream().map(Faculty::getId).collect(Collectors.toList()));
        Faculty f = new Faculty(id, Validator.requireText("Name", name), mail,
                phone == null ? "" : phone.trim(), dept, Validator.requireText("Designation", designation));
        faculty.save(f);
        return f;
    }

    public Faculty get(String id) {
        return faculty.findById(id.trim().toUpperCase())
                .orElseThrow(() -> new EntityNotFoundException("Faculty", id));
    }

    /** Removes the faculty member and un-assigns them from any course they teach. */
    public void remove(String id) {
        Faculty f = get(id);
        for (Course c : courses.findByFaculty(f.getId())) {
            c.setFacultyId(null);
            courses.save(c);
        }
        faculty.deleteById(f.getId());
    }

    public List<Faculty> list() {
        return faculty.findAll().stream().sorted(Comparator.comparing(Faculty::getId))
                .collect(Collectors.toList());
    }

    public List<Course> coursesTaught(String id) {
        return courses.findByFaculty(get(id).getId());
    }
}
