package com.university;

import com.university.repository.CourseRepository;
import com.university.repository.DepartmentRepository;
import com.university.repository.EnrollmentRepository;
import com.university.repository.FacultyRepository;
import com.university.repository.StudentRepository;
import com.university.service.CourseService;
import com.university.service.DepartmentService;
import com.university.service.EnrollmentService;
import com.university.service.FacultyService;
import com.university.service.ReportService;
import com.university.service.StudentService;

import java.nio.file.Path;

/** Composition root: builds repositories and wires them into services. */
public class AppContext {
    public final DepartmentRepository departmentRepo;
    public final StudentRepository studentRepo;
    public final FacultyRepository facultyRepo;
    public final CourseRepository courseRepo;
    public final EnrollmentRepository enrollmentRepo;

    public final DepartmentService departments;
    public final StudentService students;
    public final FacultyService faculty;
    public final CourseService courses;
    public final EnrollmentService enrollments;
    public final ReportService reports;

    public AppContext(Path dataDir) {
        departmentRepo = new DepartmentRepository(dataDir);
        studentRepo = new StudentRepository(dataDir);
        facultyRepo = new FacultyRepository(dataDir);
        courseRepo = new CourseRepository(dataDir);
        enrollmentRepo = new EnrollmentRepository(dataDir);

        departments = new DepartmentService(departmentRepo, studentRepo, facultyRepo, courseRepo);
        students = new StudentService(studentRepo, departmentRepo, enrollmentRepo);
        faculty = new FacultyService(facultyRepo, departmentRepo, courseRepo);
        courses = new CourseService(courseRepo, departmentRepo, facultyRepo, enrollmentRepo);
        enrollments = new EnrollmentService(enrollmentRepo, studentRepo, courseRepo);
        reports = new ReportService(departmentRepo, studentRepo, facultyRepo, courseRepo,
                enrollmentRepo, enrollments);
    }
}
