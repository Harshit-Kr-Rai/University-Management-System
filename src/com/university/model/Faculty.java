package com.university.model;

public class Faculty extends Person {
    private String departmentId;
    private String designation;

    public Faculty(String id, String name, String email, String phone,
                   String departmentId, String designation) {
        super(id, name, email, phone);
        this.departmentId = departmentId;
        this.designation = designation;
    }

    public String getDepartmentId() { return departmentId; }
    public String getDesignation() { return designation; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }
    public void setDesignation(String designation) { this.designation = designation; }

    @Override public String getRole() { return "Faculty"; }
}
