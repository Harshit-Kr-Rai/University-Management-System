package com.university.repository;

import com.university.model.Enrollment;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public class EnrollmentRepository extends FileRepository<Enrollment> {
    public EnrollmentRepository(Path dataDir) {
        super(dataDir.resolve("enrollments.csv"), "studentId,courseCode,marks");
    }

    @Override protected String[] toFields(Enrollment e) {
        return new String[]{e.getStudentId(), e.getCourseCode(),
                e.getMarks() == null ? "" : String.valueOf(e.getMarks())};
    }

    @Override protected Enrollment fromFields(String[] f) {
        Double marks = f[2].isEmpty() ? null : Double.valueOf(f[2]);
        return new Enrollment(f[0], f[1], marks);
    }

    public List<Enrollment> findByStudent(String studentId) {
        return findAll().stream().filter(e -> e.getStudentId().equals(studentId))
                .collect(Collectors.toList());
    }

    public List<Enrollment> findByCourse(String courseCode) {
        return findAll().stream().filter(e -> e.getCourseCode().equals(courseCode))
                .collect(Collectors.toList());
    }
}
