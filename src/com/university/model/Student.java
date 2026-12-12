package com.university.model;

public class Student extends Person {
    private String departmentId;
    private int admissionYear;

    public Student(String id, String name, String email, String phone,
                   String departmentId, int admissionYear) {
        super(id, name, email, phone);
        this.departmentId = departmentId;
        this.admissionYear = admissionYear;
    }

    public String getDepartmentId() { return departmentId; }
    public int getAdmissionYear() { return admissionYear; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }
    public void setAdmissionYear(int admissionYear) { this.admissionYear = admissionYear; }

    @Override public String getRole() { return "Student"; }
}
