package com.example.gpacalculator.database;

import com.example.gpacalculator.model.Student;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

/**
 * Data Access Object for Student operations
 * Provides CRUD operations with database
 * Automatically falls back to in-memory storage if MySQL is unavailable
 */
public class StudentDAO {
    
    /**
     * Insert a new student record
     */
    public static boolean insertStudent(Student student) {
        // Try database first
        if (!InMemoryStorage.isFallbackMode()) {
            String sql = "INSERT INTO students (roll, name, cgpa, total_credit) VALUES (?, ?, ?, ?)";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setString(1, student.getRoll());
                pstmt.setString(2, student.getName());
                pstmt.setDouble(3, student.getCgpa());
                pstmt.setDouble(4, student.getTotalCredit());
                
                int rowsAffected = pstmt.executeUpdate();
                System.out.println("Student inserted to database: " + student.getRoll());
                return rowsAffected > 0;
                
            } catch (SQLException e) {
                System.err.println("Database error, switching to in-memory mode: " + e.getMessage());
                InMemoryStorage.enableFallback();
            }
        }
        
        // Use in-memory storage as fallback
        return InMemoryStorage.insertStudent(student);
    }
    
    /**
     * Update an existing student record
     */
    public static boolean updateStudent(Student student) {
        if (!InMemoryStorage.isFallbackMode()) {
            String sql = "UPDATE students SET name = ?, cgpa = ?, total_credit = ? WHERE roll = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setString(1, student.getName());
                pstmt.setDouble(2, student.getCgpa());
                pstmt.setDouble(3, student.getTotalCredit());
                pstmt.setString(4, student.getRoll());
                
                int rowsAffected = pstmt.executeUpdate();
                System.out.println("Student updated in database: " + student.getRoll());
                return rowsAffected > 0;
                
            } catch (SQLException e) {
                System.err.println("Database error, switching to in-memory mode: " + e.getMessage());
                InMemoryStorage.enableFallback();
            }
        }
        
        return InMemoryStorage.updateStudent(student);
    }
    
    /**
     * Delete a student record by roll number
     */
    public static boolean deleteStudent(String roll) {
        if (!InMemoryStorage.isFallbackMode()) {
            String sql = "DELETE FROM students WHERE roll = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setString(1, roll);
                
                int rowsAffected = pstmt.executeUpdate();
                System.out.println("Student deleted from database: " + roll);
                return rowsAffected > 0;
                
            } catch (SQLException e) {
                System.err.println("Database error, switching to in-memory mode: " + e.getMessage());
                InMemoryStorage.enableFallback();
            }
        }
        
        return InMemoryStorage.deleteStudent(roll);
    }
    
    /**
     * Fetch a student by roll number
     */
    public static Student getStudentByRoll(String roll) {
        if (!InMemoryStorage.isFallbackMode()) {
            String sql = "SELECT * FROM students WHERE roll = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setString(1, roll);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    return new Student(
                        rs.getString("roll"),
                        rs.getString("name"),
                        rs.getDouble("cgpa"),
                        rs.getDouble("total_credit")
                    );
                }
                
            } catch (SQLException e) {
                System.err.println("Database error, switching to in-memory mode: " + e.getMessage());
                InMemoryStorage.enableFallback();
            }
        }
        
        return InMemoryStorage.getStudentByRoll(roll);
    }
    
    /**
     * Fetch all students
     */
    public static ObservableList<Student> getAllStudents() {
        if (!InMemoryStorage.isFallbackMode()) {
            ObservableList<Student> students = FXCollections.observableArrayList();
            String sql = "SELECT * FROM students ORDER BY roll";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                
                while (rs.next()) {
                    students.add(new Student(
                        rs.getString("roll"),
                        rs.getString("name"),
                        rs.getDouble("cgpa"),
                        rs.getDouble("total_credit")
                    ));
                }
                
                System.out.println("Fetched " + students.size() + " students from database");
                return students;
                
            } catch (SQLException e) {
                System.err.println("Database error, switching to in-memory mode: " + e.getMessage());
                InMemoryStorage.enableFallback();
            }
        }
        
        return InMemoryStorage.getAllStudents();
    }
    
    /**
     * Check if a student exists by roll number
     */
    public static boolean studentExists(String roll) {
        if (!InMemoryStorage.isFallbackMode()) {
            String sql = "SELECT COUNT(*) FROM students WHERE roll = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setString(1, roll);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
                
            } catch (SQLException e) {
                System.err.println("Database error, switching to in-memory mode: " + e.getMessage());
                InMemoryStorage.enableFallback();
            }
        }
        
        return InMemoryStorage.studentExists(roll);
    }
    
    /**
     * Get total number of students
     */
    public static int getTotalStudentCount() {
        if (!InMemoryStorage.isFallbackMode()) {
            String sql = "SELECT COUNT(*) FROM students";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                
                if (rs.next()) {
                    return rs.getInt(1);
                }
                
            } catch (SQLException e) {
                System.err.println("Database error, switching to in-memory mode: " + e.getMessage());
                InMemoryStorage.enableFallback();
            }
        }
        
        return InMemoryStorage.getTotalStudentCount();
    }
}
