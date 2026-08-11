package com.erp.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    // Embedded H2 Database URL (Runs in-memory or local file without needing external installation)
    private static final String DB_URL = "jdbc:h2:./data/student_erp_db;DB_CLOSE_DELAY=-1";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";

    static {
        try {
            Class.forName("org.h2.Driver");
            initTables();
        } catch (ClassNotFoundException e) {
            System.err.println("⚠️ H2 JDBC Driver not found. Ensure h2 jar is added to classpath.");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private static void initTables() {
        String createStudentsTable = """
            CREATE TABLE IF NOT EXISTS students (
                id VARCHAR(50) PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                email VARCHAR(100) NOT NULL,
                department VARCHAR(50) NOT NULL
            );
        """;

        String createGradesTable = """
            CREATE TABLE IF NOT EXISTS grades (
                id INT AUTO_INCREMENT PRIMARY KEY,
                student_id VARCHAR(50),
                course_code VARCHAR(20),
                course_name VARCHAR(100),
                score DOUBLE,
                FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
            );
        """;

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createStudentsTable);
            stmt.execute(createGradesTable);
            System.out.println("🗄️ Database Tables Initialized Successfully (JDBC Ready).");
        } catch (SQLException e) {
            System.err.println("⚠️ Error initializing database tables: " + e.getMessage());
        }
    }
}