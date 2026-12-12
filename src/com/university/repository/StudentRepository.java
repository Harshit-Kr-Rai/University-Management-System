package com.university.repository;

import com.university.model.Student;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class StudentRepository extends FileRepository<Student> {
    public StudentRepository(Path dataDir) {
        super(dataDir.resolve("students.csv"), "id,name,email,phone,departmentId,admissionYear");
    }

    @Override protected String[] toFields(Student s) {
        return new String[]{s.getId(), s.getName(), s.getEmail(), s.getPhone(),
                s.getDepartmentId(), String.valueOf(s.getAdmissionYear())};
    }

    @Override protected Student fromFields(String[] f) {
        return new Student(f[0], f[1], f[2], f[3], f[4], Integer.parseInt(f[5]));
    }

    public List<Student> findByDepartment(String departmentId) {
        return findAll().stream().filter(s -> s.getDepartmentId().equals(departmentId))
                .collect(Collectors.toList());
    }

    public Optional<Student> findByEmail(String email) {
        return findAll().stream().filter(s -> s.getEmail().equalsIgnoreCase(email)).findFirst();
    }
}
