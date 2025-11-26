package com.example.gpacalculator.database;

import com.example.gpacalculator.model.Student;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Persistent File-based Storage
 * Saves data to a file so it persists across application restarts
 */
public class InMemoryStorage {
    
    private static final Map<String, Student> students = new HashMap<>();
    private static boolean useFallback = false;
    private static final String DATA_FILE = "students_data.ser";
    
    static {
        // Load data from file when class is initialized
        loadFromFile();
    }
    
    public static void enableFallback() {
        useFallback = true;
        loadFromFile(); // Load existing data when switching to file mode
        System.out.println("⚠️ Using file-based storage (MySQL not available)");
    }
    
    public static boolean isFallbackMode() {
        return useFallback;
    }
    
    private static void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(students);
            System.out.println("✓ Data saved to file");
        } catch (IOException e) {
            System.err.println("Error saving data to file: " + e.getMessage());
        }
    }
    
    @SuppressWarnings("unchecked")
    private static void loadFromFile() {
        File file = new File(DATA_FILE);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
                Map<String, Student> loadedData = (Map<String, Student>) ois.readObject();
                students.putAll(loadedData);
                System.out.println("✓ Loaded " + students.size() + " students from file");
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Error loading data from file: " + e.getMessage());
            }
        }
    }
    
    public static boolean insertStudent(Student student) {
        if (students.containsKey(student.getRoll())) {
            return false; // Already exists
        }
        students.put(student.getRoll(), student);
        saveToFile(); // Save after each operation
        System.out.println("✓ Student stored: " + student.getRoll());
        return true;
    }
    
    public static boolean updateStudent(Student student) {
        if (!students.containsKey(student.getRoll())) {
            return false; // Doesn't exist
        }
        students.put(student.getRoll(), student);
        saveToFile(); // Save after each operation
        System.out.println("✓ Student updated: " + student.getRoll());
        return true;
    }
    
    public static boolean deleteStudent(String roll) {
        if (students.remove(roll) != null) {
            saveToFile(); // Save after each operation
            System.out.println("✓ Student deleted: " + roll);
            return true;
        }
        return false;
    }
    
    public static Student getStudentByRoll(String roll) {
        return students.get(roll);
    }
    
    public static ObservableList<Student> getAllStudents() {
        return FXCollections.observableArrayList(students.values());
    }
    
    public static boolean studentExists(String roll) {
        return students.containsKey(roll);
    }
    
    public static int getTotalStudentCount() {
        return students.size();
    }
    
    public static void clear() {
        students.clear();
        saveToFile();
    }
}
