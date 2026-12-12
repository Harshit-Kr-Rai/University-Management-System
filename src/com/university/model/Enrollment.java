package com.university.model;

/** Links a student to a course and optionally stores the marks obtained. */
public class Enrollment implements Identifiable {
    private final String studentId;
    private final String courseCode;
    private Double marks;   // null until graded

    public Enrollment(String studentId, String courseCode, Double marks) {
        this.studentId = studentId;
        this.courseCode = courseCode;
        this.marks = marks;
    }

    public static String makeId(String studentId, String courseCode) {
        return studentId + ":" + courseCode;
    }

    @Override public String getId() { return makeId(studentId, courseCode); }
    public String getStudentId() { return studentId; }
    public String getCourseCode() { return courseCode; }
    public Double getMarks() { return marks; }
    public void setMarks(Double marks) { this.marks = marks; }
    public boolean isGraded() { return marks != null; }
    public String getGrade() { return marks == null ? "-" : Grade.letter(marks); }

    @Override public String toString() {
        return "Enrollment[" + studentId + " -> " + courseCode + ", marks=" + marks + "]";
    }
}
