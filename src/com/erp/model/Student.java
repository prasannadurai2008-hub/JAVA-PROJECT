package com.erp.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Student subclass extending Person and implementing Cloneable interface.
 */
public class Student extends Person implements Cloneable {
    private Department department;
    private final List<GradeRecord> grades;
    private final AcademicProfile profile; // Inner class reference

    // Constructor Chaining
    public Student(String id, String name, String email, Department department) {
        super(id, name, email); // Calls Person constructor
        this.department = department;
        this.grades = new ArrayList<>();
        this.profile = new AcademicProfile("ACTIVE", 1);
    }

    public void addGrade(GradeRecord grade) {
        this.grades.add(grade);
    }

    public List<GradeRecord> getGrades() {
        return new ArrayList<>(grades); // Defensive copy
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public AcademicProfile getProfile() {
        return profile;
    }

    @Override
    public String getRoleDetails() {
        return "Student in Department: " + department.getFullName() + " [Status: " + profile.getAcademicStatus() + "]";
    }

    // Object Cloning Implementation
    @Override
    public Student clone() {
        try {
            Student cloned = (Student) super.clone();
            // Note: grades list is recreated for a clean clone instance state
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Cloning failed", e);
        }
    }

    /**
     * Inner Class showcasing encapsulation of internal academic state.
     */
    public class AcademicProfile {
        private String academicStatus;
        private int currentSemester;

        public AcademicProfile(String academicStatus, int currentSemester) {
            this.academicStatus = academicStatus;
            this.currentSemester = currentSemester;
        }

        public String getAcademicStatus() {
            return academicStatus;
        }

        public void setAcademicStatus(String academicStatus) {
            this.academicStatus = academicStatus;
        }

        public int getCurrentSemester() {
            return currentSemester;
        }

        public void setCurrentSemester(int currentSemester) {
            this.currentSemester = currentSemester;
        }
    }
}