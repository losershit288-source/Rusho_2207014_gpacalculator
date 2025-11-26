package com.example.gpacalculator.model;

import javafx.beans.property.*;
import java.io.Serializable;
import java.io.ObjectOutputStream;
import java.io.ObjectInputStream;
import java.io.IOException;

/**
 * Student Model Class with Observable Properties
 * Represents a student record with roll number, name, CGPA, and total credits
 * Serializable for persistent file storage
 */
public class Student implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private transient StringProperty roll;
    private transient StringProperty name;
    private transient DoubleProperty cgpa;
    private transient DoubleProperty totalCredit;
    
    // Actual data for serialization
    private String rollValue;
    private String nameValue;
    private double cgpaValue;
    private double totalCreditValue;
    
    /**
     * Constructor with all parameters
     */
    public Student(String roll, String name, double cgpa, double totalCredit) {
        this.rollValue = roll;
        this.nameValue = name;
        this.cgpaValue = cgpa;
        this.totalCreditValue = totalCredit;
        initializeProperties();
    }
    
    /**
     * Default constructor
     */
    public Student() {
        this("", "", 0.0, 0.0);
    }
    
    private void initializeProperties() {
        this.roll = new SimpleStringProperty(rollValue);
        this.name = new SimpleStringProperty(nameValue);
        this.cgpa = new SimpleDoubleProperty(cgpaValue);
        this.totalCredit = new SimpleDoubleProperty(totalCreditValue);
    }
    
    // Custom serialization to handle transient fields
    private void writeObject(ObjectOutputStream out) throws IOException {
        // Update values from properties before serialization
        if (roll != null) rollValue = roll.get();
        if (name != null) nameValue = name.get();
        if (cgpa != null) cgpaValue = cgpa.get();
        if (totalCredit != null) totalCreditValue = totalCredit.get();
        out.defaultWriteObject();
    }
    
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        // Reinitialize properties after deserialization
        initializeProperties();
    }
    
    // Roll property methods
    public String getRoll() {
        return roll != null ? roll.get() : rollValue;
    }
    
    public void setRoll(String roll) {
        this.rollValue = roll;
        if (this.roll != null) {
            this.roll.set(roll);
        }
    }
    
    public StringProperty rollProperty() {
        if (roll == null) initializeProperties();
        return roll;
    }
    
    // Name property methods
    public String getName() {
        return name != null ? name.get() : nameValue;
    }
    
    public void setName(String name) {
        this.nameValue = name;
        if (this.name != null) {
            this.name.set(name);
        }
    }
    
    public StringProperty nameProperty() {
        if (name == null) initializeProperties();
        return name;
    }
    
    // CGPA property methods
    public double getCgpa() {
        return cgpa != null ? cgpa.get() : cgpaValue;
    }
    
    public void setCgpa(double cgpa) {
        this.cgpaValue = cgpa;
        if (this.cgpa != null) {
            this.cgpa.set(cgpa);
        }
    }
    
    public DoubleProperty cgpaProperty() {
        if (cgpa == null) initializeProperties();
        return cgpa;
    }
    
    // Total Credit property methods
    public double getTotalCredit() {
        return totalCredit != null ? totalCredit.get() : totalCreditValue;
    }
    
    public void setTotalCredit(double totalCredit) {
        this.totalCreditValue = totalCredit;
        if (this.totalCredit != null) {
            this.totalCredit.set(totalCredit);
        }
    }
    
    public DoubleProperty totalCreditProperty() {
        if (totalCredit == null) initializeProperties();
        return totalCredit;
    }
    
    @Override
    public String toString() {
        return "Student{" +
                "roll='" + getRoll() + '\'' +
                ", name='" + getName() + '\'' +
                ", cgpa=" + getCgpa() +
                ", totalCredit=" + getTotalCredit() +
                '}';
    }
}
