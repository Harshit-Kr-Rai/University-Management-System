package com.university.repository;

import com.university.model.Department;

import java.nio.file.Path;

public class DepartmentRepository extends FileRepository<Department> {
    public DepartmentRepository(Path dataDir) {
        super(dataDir.resolve("departments.csv"), "code,name,headName");
    }

    @Override protected String[] toFields(Department d) {
        return new String[]{d.getCode(), d.getName(), d.getHeadName()};
    }

    @Override protected Department fromFields(String[] f) {
        return new Department(f[0], f[1], f[2]);
    }
}
