package com.university.model;

public class Course implements Identifiable {
    private final String code;
    private String title;
    private int credits;
    private String departmentId;
    private String facultyId;   // may be null (unassigned)
    private int capacity;

    public Course(String code, String title, int credits, String departmentId,
                  String facultyId, int capacity) {
        this.code = code;
        this.title = title;
        this.credits = credits;
        this.departmentId = departmentId;
        this.facultyId = facultyId;
        this.capacity = capacity;
    }

    @Override public String getId() { return code; }
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public int getCredits() { return credits; }
    public String getDepartmentId() { return departmentId; }
    public String getFacultyId() { return facultyId; }
    public int getCapacity() { return capacity; }
    public void setTitle(String title) { this.title = title; }
    public void setCredits(int credits) { this.credits = credits; }
    public void setFacultyId(String facultyId) { this.facultyId = facultyId; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    @Override public String toString() { return "Course[" + code + ", " + title + "]"; }
}
