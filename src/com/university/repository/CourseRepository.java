package com.university.repository;

import com.university.model.Course;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public class CourseRepository extends FileRepository<Course> {
    public CourseRepository(Path dataDir) {
        super(dataDir.resolve("courses.csv"), "code,title,credits,departmentId,facultyId,capacity");
    }

    @Override protected String[] toFields(Course c) {
        return new String[]{c.getCode(), c.getTitle(), String.valueOf(c.getCredits()),
                c.getDepartmentId(), c.getFacultyId(), String.valueOf(c.getCapacity())};
    }

    @Override protected Course fromFields(String[] f) {
        String faculty = f[4].isEmpty() ? null : f[4];
        return new Course(f[0], f[1], Integer.parseInt(f[2]), f[3], faculty, Integer.parseInt(f[5]));
    }

    public List<Course> findByDepartment(String departmentId) {
        return findAll().stream().filter(c -> c.getDepartmentId().equals(departmentId))
                .collect(Collectors.toList());
    }

    public List<Course> findByFaculty(String facultyId) {
        return findAll().stream().filter(c -> facultyId.equals(c.getFacultyId()))
                .collect(Collectors.toList());
    }
}
