package com.example.gpacalculator.util;

import com.example.gpacalculator.model.Student;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * JSON Utility for exporting and importing student data
 */
public class JsonUtil {
    
    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();
    
    /**
     * Export students to JSON file
     */
    public static boolean exportToJson(List<Student> students, String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            gson.toJson(students, writer);
            System.out.println("Data exported to: " + filePath);
            return true;
        } catch (IOException e) {
            System.err.println("Error exporting to JSON: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Import students from JSON file
     */
    public static List<Student> importFromJson(String filePath) {
        try (FileReader reader = new FileReader(filePath)) {
            Type studentListType = new TypeToken<ArrayList<StudentJson>>(){}.getType();
            List<StudentJson> jsonStudents = gson.fromJson(reader, studentListType);
            
            // Convert JSON objects to Student objects with observable properties
            List<Student> students = new ArrayList<>();
            for (StudentJson js : jsonStudents) {
                students.add(new Student(js.roll, js.name, js.cgpa, js.totalCredit));
            }
            
            System.out.println("Data imported from: " + filePath);
            return students;
            
        } catch (IOException e) {
            System.err.println("Error importing from JSON: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Convert Student to JSON string
     */
    public static String toJson(Student student) {
        StudentJson js = new StudentJson();
        js.roll = student.getRoll();
        js.name = student.getName();
        js.cgpa = student.getCgpa();
        js.totalCredit = student.getTotalCredit();
        return gson.toJson(js);
    }
    
    /**
     * Convert Student list to JSON string
     */
    public static String toJson(List<Student> students) {
        List<StudentJson> jsonStudents = new ArrayList<>();
        for (Student s : students) {
            StudentJson js = new StudentJson();
            js.roll = s.getRoll();
            js.name = s.getName();
            js.cgpa = s.getCgpa();
            js.totalCredit = s.getTotalCredit();
            jsonStudents.add(js);
        }
        return gson.toJson(jsonStudents);
    }
    
    /**
     * Simple POJO for JSON serialization
     */
    private static class StudentJson {
        String roll;
        String name;
        double cgpa;
        double totalCredit;
    }
}
