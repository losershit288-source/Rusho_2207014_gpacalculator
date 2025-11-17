package com.example.gpacalculator;

import javafx.util.Pair;

public class MyStudentData {
    private String courseName;
    private String courseCode;
    private Double courseCredit;
    private String teacher1;
    private String teacher2;
    private Pair<String, Double> gradePair;

    public MyStudentData(String courseName, String courseCode, Double courseCredit,
                         String teacher1, String teacher2, Pair<String, Double> gradePair) {
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.courseCredit = courseCredit;
        this.teacher1 = teacher1;
        this.teacher2 = teacher2;
        this.gradePair = gradePair;
    }

    public String getCourseName() { return courseName; }
    public String getCourseCode() { return courseCode; }
    public Double getCourseCredit() { return courseCredit; }
    public String getTeacher1() { return teacher1; }
    public String getTeacher2() { return teacher2; }
    public Pair<String, Double> getGradePair() { return gradePair; }
}
