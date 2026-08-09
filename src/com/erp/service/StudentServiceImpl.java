package com.erp.service;

import com.erp.model.GradeRecord;
import com.erp.model.Student;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class StudentServiceImpl implements StudentOperations {
    private final List<Student> studentDatabase = new ArrayList<>();

    @Override
    public void registerStudent(Student student) {
        studentDatabase.add(student);
    }

    @Override
    public Optional<Student> findStudentById(String id) {
        return studentDatabase.stream()
                .filter(s -> s.getId().equalsIgnoreCase(id))
                .findFirst();
    }

    @Override
    public List<Student> getAllStudents() {
        return new ArrayList<>(studentDatabase);
    }

    @Override
    public double calculateGPA(String studentId) {
        return findStudentById(studentId)
                .map(student -> {
                    List<GradeRecord> grades = student.getGrades();
                    if (grades.isEmpty()) return 0.0;
                    return grades.stream()
                            .mapToDouble(GradeRecord::score)
                            .average()
                            .orElse(0.0);
                })
                .orElse(0.0);
    }

    // =========================================================================
    // NOVELTY 1: SMART ACADEMIC RISK PREDICTOR
    // =========================================================================
    @Override
    public String predictAcademicRisk(String studentId) {
        Optional<Student> opt = findStudentById(studentId);
        if (opt.isEmpty()) {
            return "❌ Student with ID " + studentId + " was not found in the portal.";
        }

        Student student = opt.get();
        List<GradeRecord> grades = student.getGrades();

        if (grades.isEmpty()) {
            return "🟡 STATUS: UNASSESSED (No academic records/grades found).";
        }

        double gpa = calculateGPA(studentId);

        // Count courses scored below passing threshold (< 50.0) using Streams
        long failingCourses = grades.stream()
                .filter(g -> g.score() < 50.0)
                .count();

        // Trend Check: Check if the latest grade is dropping
        boolean downwardTrend = false;
        if (grades.size() >= 2) {
            double latestScore = grades.get(grades.size() - 1).score();
            if (latestScore < 60.0) downwardTrend = true;
        }

        // Multi-Factor Risk Matrix Assessment
        if (gpa < 50.0 || failingCourses >= 2) {
            return "🔴 HIGH RISK: Critical probation warning! Failed (" + failingCourses + ") core subjects. Immediate counseling needed.";
        } else if (gpa < 65.0 || failingCourses == 1 || downwardTrend) {
            return "🟡 MODERATE RISK: Academic performance is near warning threshold. Peer tutoring recommended.";
        } else if (gpa >= 85.0) {
            return "🟢 LOW RISK: Stellar academic performance! Qualified for honors track.";
        } else {
            return "🟢 LOW RISK: Satisfactory academic progress maintained.";
        }
    }

    // =========================================================================
    // NOVELTY 2: SCHOLARSHIP ELIGIBILITY ANALYZER
    // =========================================================================
    @Override
    public Map<String, Object> analyzeScholarshipEligibility(String studentId) {
        Map<String, Object> report = new LinkedHashMap<>();
        Optional<Student> opt = findStudentById(studentId);

        if (opt.isEmpty()) {
            report.put("Error", "Student record not found.");
            return report;
        }

        Student student = opt.get();
        double gpa = calculateGPA(studentId);
        List<GradeRecord> grades = student.getGrades();

        report.put("Student ID", student.getId());
        report.put("Student Name", student.getName());
        report.put("Cumulative Avg", String.format("%.2f%%", gpa));

        if (grades.isEmpty()) {
            report.put("Eligibility Status", "INELIGIBLE");
            report.put("Award Tier", "None");
            report.put("Tuition Waiver", "0%");
            report.put("Decision Reason", "No academic records available to evaluate.");
            return report;
        }

        // Rule Check: Any failing score disqualifies scholarship
        boolean hasFailingGrade = grades.stream().anyMatch(g -> g.score() < 50.0);

        if (hasFailingGrade) {
            report.put("Eligibility Status", "INELIGIBLE");
            report.put("Award Tier", "None");
            report.put("Tuition Waiver", "0%");
            report.put("Decision Reason", "Disqualified due to failing marks in 1 or more subjects.");
        } else if (gpa >= 90.0) {
            report.put("Eligibility Status", "ELIGIBLE");
            report.put("Award Tier", "President's Merit Tier 1");
            report.put("Tuition Waiver", "100% Full Scholarship");
            report.put("Decision Reason", "Outstanding academic excellence (GPA >= 90.0%).");
        } else if (gpa >= 80.0) {
            report.put("Eligibility Status", "ELIGIBLE");
            report.put("Award Tier", "Dean's Honor Tier 2");
            report.put("Tuition Waiver", "50% Partial Scholarship");
            report.put("Decision Reason", "High academic standing (GPA >= 80.0%).");
        } else if (gpa >= 75.0) {
            report.put("Eligibility Status", "ELIGIBLE");
            report.put("Award Tier", "Academic Advancement Grant");
            report.put("Tuition Waiver", "25% Fee Rebate");
            report.put("Decision Reason", "Satisfactory progress meeting minimum threshold (GPA >= 75.0%).");
        } else {
            report.put("Eligibility Status", "INELIGIBLE");
            report.put("Award Tier", "None");
            report.put("Tuition Waiver", "0%");
            report.put("Decision Reason", "Average GPA is below the 75.0% scholarship cutoff.");
        }

        return report;
    }
}