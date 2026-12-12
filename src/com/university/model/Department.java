package com.university.model;

public class Department implements Identifiable {
    private final String code;
    private String name;
    private String headName;

    public Department(String code, String name, String headName) {
        this.code = code;
        this.name = name;
        this.headName = headName;
    }

    @Override public String getId() { return code; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getHeadName() { return headName; }
    public void setName(String name) { this.name = name; }
    public void setHeadName(String headName) { this.headName = headName; }

    @Override public String toString() { return "Department[" + code + ", " + name + "]"; }
}
