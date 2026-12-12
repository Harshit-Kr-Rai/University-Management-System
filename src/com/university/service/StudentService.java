package com.university.service;

import com.university.exception.DuplicateEntityException;
import com.university.exception.EntityNotFoundException;
import com.university.model.Enrollment;
import com.university.model.Student;
import com.university.repository.DepartmentRepository;
import com.university.repository.EnrollmentRepository;
import com.university.repository.StudentRepository;
import com.university.util.IdGenerator;
import com.university.util.Validator;

import java.time.Year;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class StudentService {
    private final StudentRepository students;
    private final DepartmentRepository departments;
    private final EnrollmentRepository enrollments;

    public StudentService(StudentRepository students, DepartmentRepository departments,
                          EnrollmentRepository enrollments) {
        this.students = students;
        this.departments = departments;
        this.enrollments = enrollments;
    }

    public Student register(String name, String email, String phone, String departmentId, int admissionYear) {
        String mail = Validator.requireEmail(email);
        if (students.findByEmail(mail).isPresent()) {
            throw new DuplicateEntityException("A student with email " + mail + " already exists.");
        }
        String dept = requireDepartment(departmentId);
        Validator.requireRange("Admission year", admissionYear, 1950, Year.now().getValue() + 1);
        String id = IdGenerator.next("S", 4,
                students.findAll().stream().map(Student::getId).collect(Collectors.toList()));
        Student s = new Student(id, Validator.requireText("Name", name), mail,
                phone == null ? "" : phone.trim(), dept, admissionYear);
        students.save(s);
        return s;
    }

    public Student get(String id) {
        return students.findById(id.trim().toUpperCase())
                .orElseThrow(() -> new EntityNotFoundException("Student", id));
    }

    /** Blank arguments keep the current value. */
    public Student update(String id, String name, String email, String phone, String departmentId) {
        Student s = get(id);
        if (!isBlank(name)) s.setName(name.trim());
        if (!isBlank(email)) {
            String mail = Validator.requireEmail(email);
            students.findByEmail(mail).filter(o -> !o.getId().equals(s.getId())).ifPresent(o -> {
                throw new DuplicateEntityException("Email already used by " + o.getId());
            });
            s.setEmail(mail);
        }
        if (!isBlank(phone)) s.setPhone(phone.trim());
        if (!isBlank(departmentId)) s.setDepartmentId(requireDepartment(departmentId));
        students.save(s);
        return s;
    }

    /** Deletes the student and all of their enrollments. */
    public void delete(String id) {
        Student s = get(id);
        for (Enrollment e : enrollments.findByStudent(s.getId())) enrollments.deleteById(e.getId());
        students.deleteById(s.getId());
    }

    public List<Student> list() {
        return students.findAll().stream().sorted(Comparator.comparing(Student::getId))
                .collect(Collectors.toList());
    }

    public List<Student> search(String text) {
        String q = text.trim().toLowerCase();
        return list().stream().filter(s -> s.getName().toLowerCase().contains(q)
                || s.getId().toLowerCase().equals(q) || s.getEmail().contains(q))
                .collect(Collectors.toList());
    }

    public List<Student> listByDepartment(String departmentId) {
        return students.findByDepartment(departmentId.trim().toUpperCase());
    }

    private String requireDepartment(String id) {
        String d = Validator.requireText("Department", id).toUpperCase();
        if (!departments.existsById(d)) throw new EntityNotFoundException("Department", d);
        return d;
    }

    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}
