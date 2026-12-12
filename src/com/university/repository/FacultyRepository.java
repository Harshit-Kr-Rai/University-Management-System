package com.university.repository;

import com.university.model.Faculty;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class FacultyRepository extends FileRepository<Faculty> {
    public FacultyRepository(Path dataDir) {
        super(dataDir.resolve("faculty.csv"), "id,name,email,phone,departmentId,designation");
    }

    @Override protected String[] toFields(Faculty f) {
        return new String[]{f.getId(), f.getName(), f.getEmail(), f.getPhone(),
                f.getDepartmentId(), f.getDesignation()};
    }

    @Override protected Faculty fromFields(String[] f) {
        return new Faculty(f[0], f[1], f[2], f[3], f[4], f[5]);
    }

    public List<Faculty> findByDepartment(String departmentId) {
        return findAll().stream().filter(f -> f.getDepartmentId().equals(departmentId))
                .collect(Collectors.toList());
    }

    public Optional<Faculty> findByEmail(String email) {
        return findAll().stream().filter(f -> f.getEmail().equalsIgnoreCase(email)).findFirst();
    }
}
