package com.erp.main;

import com.erp.exception.StudentNotFoundException;
import com.erp.model.Department;
import com.erp.model.GradeRecord;
import com.erp.model.Student;
import com.erp.service.StudentServiceImpl;
import com.erp.util.ReportGenerator;
import com.erp.util.StringFormatter;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class MainApp {
    private static final StudentServiceImpl studentService = new StudentServiceImpl();

    public static void main(String[] args) {
        // Seed data ONLY if database file is empty on first boot
        if (studentService.getAllStudents().isEmpty()) {
            seedInitialData();
        }

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println(StringFormatter.formatHeader("WELCOME TO STUDENT ERP PORTAL (4 Modules Completed)"));

        while (running) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. View All Students");
            System.out.println("2. Add New Student (Auto-Saves to File)");
            System.out.println("3. Add Grade to Student");
            System.out.println("4. View Student GPA & Report");
            System.out.println("5. 🧠 Smart Academic Risk Predictor ⭐");
            System.out.println("6. 🎓 Scholarship Eligibility Analyzer ⭐");
            System.out.println("7. Exit");
            System.out.print("Select an option (1-7): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> listStudents();
                case "2" -> addStudent(scanner);
                case "3" -> addGrade(scanner);
                case "4" -> generateReport(scanner);
                case "5" -> runRiskPredictor(scanner);
                case "6" -> runScholarshipAnalyzer(scanner);
                case "7" -> {
                    System.out.println("Exiting Student ERP Portal. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid option! Please enter a number between 1 and 7.");
            }
        }
        scanner.close();
    }

    private static void seedInitialData() {
        Student s1 = new Student("STU101", "Alice Smith", "alice@university.edu", Department.COMPUTER_SCIENCE);
        s1.addGrade(new GradeRecord("CS101", "Data Structures", 95.0));
        s1.addGrade(new GradeRecord("CS102", "Java Programming", 91.5));

        Student s2 = new Student("STU102", "Bob Jones", "bob@university.edu", Department.INFORMATION_TECHNOLOGY);
        s2.addGrade(new GradeRecord("IT201", "Web Development", 42.0));
        s2.addGrade(new GradeRecord("IT202", "Database Systems", 46.0));

        studentService.registerStudent(s1);
        studentService.registerStudent(s2);
    }

    private static void listStudents() {
        List<Student> students = studentService.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        System.out.println(StringFormatter.formatHeader("Registered Students"));
        students.forEach(s -> System.out.println(s.getId() + " | " + s.getName() + " | " + s.getDepartment()));
    }

    private static void addStudent(Scanner scanner) {
        System.out.print("Enter Student ID: ");
        String id = scanner.nextLine();
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();

        System.out.println("Select Department: 1. CS | 2. IT | 3. ECE");
        String deptChoice = scanner.nextLine();
        Department dept = switch (deptChoice) {
            case "2" -> Department.INFORMATION_TECHNOLOGY;
            case "3" -> Department.ELECTRONICS;
            default -> Department.COMPUTER_SCIENCE;
        };

        Student student = new Student(id, name, email, dept);
        studentService.registerStudent(student);
        System.out.println("✔ Student registered and saved to persistent file database!");
    }

    private static void addGrade(Scanner scanner) {
        System.out.print("Enter Student ID: ");
        String id = scanner.nextLine();

        System.out.print("Enter Course Code: ");
        String code = scanner.nextLine();
        System.out.print("Enter Course Name: ");
        String cName = scanner.nextLine();
        System.out.print("Enter Marks (0-100): ");
        double score = Double.parseDouble(scanner.nextLine());

        try {
            GradeRecord grade = new GradeRecord(code, cName, score);
            studentService.addGradeToStudent(id, grade);
            System.out.println("✔ Grade record added and updated in storage file!");
        } catch (StudentNotFoundException e) {
            System.err.println("❌ " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("❌ Validation Error: " + e.getMessage());
        }
    }

    private static void generateReport(Scanner scanner) {
        System.out.print("Enter Student ID: ");
        String id = scanner.nextLine();
        try {
            Student s = studentService.getStudentOrThrow(id);
            System.out.println("\n" + ReportGenerator.formatEntitySummary(s));
            System.out.println("Calculated Average Score/GPA: " + String.format("%.2f", studentService.calculateGPA(id)));

            System.out.println("Grades Break Down:");
            s.getGrades().forEach(g -> System.out.println("  " + ReportGenerator.formatEntitySummary(g)));
        } catch (StudentNotFoundException e) {
            System.err.println("❌ " + e.getMessage());
        }
    }

    private static void runRiskPredictor(Scanner scanner) {
        System.out.print("Enter Student ID to evaluate Academic Risk: ");
        String id = scanner.nextLine();
        System.out.println("\n--- ACADEMIC RISK EVALUATION ---");
        System.out.println(studentService.predictAcademicRisk(id));
    }

    private static void runScholarshipAnalyzer(Scanner scanner) {
        System.out.print("Enter Student ID to check Scholarship Eligibility: ");
        String id = scanner.nextLine();
        Map<String, Object> report = studentService.analyzeScholarshipEligibility(id);

        System.out.println(StringFormatter.formatHeader("SCHOLARSHIP ANALYSIS REPORT"));
        report.forEach((key, value) -> System.out.printf(" %-20s : %s\n", key, value));
        System.out.println("==================================================");
    }
}