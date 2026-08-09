package com.erp.main;

import com.erp.model.Department;
import com.erp.model.GradeRecord;
import com.erp.model.Student;
import com.erp.service.StudentServiceImpl;
import com.erp.util.ReportGenerator;

import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.Executors;

public class MainApp {
    private static final StudentServiceImpl studentService = new StudentServiceImpl();

    public static void main(String[] args) {
        // Pre-populate initial demo data using Java 21 Virtual Threads
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            executor.submit(MainApp::seedInitialData);
        }

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("==================================================");
        System.out.println("   WELCOME TO STUDENT ERP PORTAL (Java 21)");
        System.out.println("==================================================");

        while (running) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. View All Students");
            System.out.println("2. Add New Student");
            System.out.println("3. Add Grade to Student");
            System.out.println("4. View Student GPA & Report (Pattern Matching)");
            System.out.println("5. 🧠 Smart Academic Risk Predictor ⭐");
            System.out.println("6. 🎓 Scholarship Eligibility Analyzer ⭐");
            System.out.println("7. Test Object Cloning Demo");
            System.out.println("8. Exit");
            System.out.print("Select an option (1-8): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> listStudents();
                case "2" -> addStudent(scanner);
                case "3" -> addGrade(scanner);
                case "4" -> generateReport(scanner);
                case "5" -> runRiskPredictor(scanner);
                case "6" -> runScholarshipAnalyzer(scanner);
                case "7" -> demonstrateCloning();
                case "8" -> {
                    System.out.println("Exiting Student ERP Portal. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid option! Please enter a number between 1 and 8.");
            }
        }
        scanner.close();
    }

    private static void seedInitialData() {
        // High performer (For testing Scholarship eligibility)
        Student s1 = new Student("STU101", "Alice Smith", "alice@university.edu", Department.COMPUTER_SCIENCE);
        s1.addGrade(new GradeRecord("CS101", "Data Structures", 95.0));
        s1.addGrade(new GradeRecord("CS102", "Java Programming", 91.5));

        // Struggling performer (For testing Academic Risk prediction)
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
        System.out.println("\n--- Registered Students ---");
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
        System.out.println("✔ Student registered successfully!");
    }

    private static void addGrade(Scanner scanner) {
        System.out.print("Enter Student ID: ");
        String id = scanner.nextLine();
        var studentOpt = studentService.findStudentById(id);

        if (studentOpt.isEmpty()) {
            System.out.println("Student not found!");
            return;
        }

        System.out.print("Enter Course Code: ");
        String code = scanner.nextLine();
        System.out.print("Enter Course Name: ");
        String cName = scanner.nextLine();
        System.out.print("Enter Marks (0-100): ");
        double score = Double.parseDouble(scanner.nextLine());

        GradeRecord grade = new GradeRecord(code, cName, score);
        studentOpt.get().addGrade(grade);
        System.out.println("✔ Grade record added!");
    }

    private static void generateReport(Scanner scanner) {
        System.out.print("Enter Student ID: ");
        String id = scanner.nextLine();
        var studentOpt = studentService.findStudentById(id);

        if (studentOpt.isEmpty()) {
            System.out.println("Student not found!");
            return;
        }

        Student s = studentOpt.get();
        System.out.println("\n" + ReportGenerator.formatEntitySummary(s));
        System.out.println("Calculated Average Score/GPA: " + String.format("%.2f", studentService.calculateGPA(id)));

        System.out.println("Grades Break Down:");
        s.getGrades().forEach(g -> System.out.println("  " + ReportGenerator.formatEntitySummary(g)));
    }

    private static void runRiskPredictor(Scanner scanner) {
        System.out.print("Enter Student ID to evaluate Academic Risk: ");
        String id = scanner.nextLine();
        System.out.println("\n--- ACADEMIC RISK EVALUATION ---");
        String result = studentService.predictAcademicRisk(id);
        System.out.println(result);
    }

    private static void runScholarshipAnalyzer(Scanner scanner) {
        System.out.print("Enter Student ID to check Scholarship Eligibility: ");
        String id = scanner.nextLine();
        Map<String, Object> report = studentService.analyzeScholarshipEligibility(id);

        System.out.println("\n==================================================");
        System.out.println("         SCHOLARSHIP ANALYSIS REPORT              ");
        System.out.println("==================================================");
        report.forEach((key, value) -> System.out.printf(" %-20s : %s\n", key, value));
        System.out.println("==================================================");
    }

    private static void demonstrateCloning() {
        var firstOpt = studentService.getAllStudents().stream().findFirst();
        if (firstOpt.isPresent()) {
            Student original = firstOpt.get();
            Student cloned = original.clone();
            cloned.setName(original.getName() + " (Cloned Copy)");

            System.out.println("\n--- Deep Copy / Cloning Demo ---");
            System.out.println("Original: " + original.getName());
            System.out.println("Cloned  : " + cloned.getName());
        } else {
            System.out.println("Register a student first to test cloning.");
        }
    }
}