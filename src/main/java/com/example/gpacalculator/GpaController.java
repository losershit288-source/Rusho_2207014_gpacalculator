
package com.example.gpacalculator;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import javafx.util.Pair;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import java.io.IOException;

public class GpaController {

    @FXML private Button calculateBtn;
    @FXML private TextField totalCreditField;
    @FXML private TextField courseNameField;
    @FXML private TextField courseCodeField;
    @FXML private TextField courseCreditField;
    @FXML private TextField teacher1Field;
    @FXML private TextField teacher2Field;
    @FXML private TextField gradeField;
    @FXML private Button submitBtn;
    @FXML private Button addCourseBtn;
    @FXML private Label warningLabel;
    @FXML private ListView<String> courseListView;
    @FXML private HBox deleteBox;
    @FXML private Button strtBtn;

    @FXML
    private void goToMainPage(ActionEvent event) throws IOException {
        MyDataStore.student.clear();
        MyDataStore.summations = 0.0;
        MyDataStore.total = 0.0;

        Parent root = FXMLLoader.load(getClass().getResource("mainPage.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Main Page");
        scene.getStylesheets().add(GpaApp.class.getResource("style.css").toExternalForm());
        stage.show();
    }

    @FXML
    private void returnHomePage(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("hello-view.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("GPA Calculator");
        scene.getStylesheets().add(GpaApp.class.getResource("style.css").toExternalForm());
        stage.show();
    }

    @FXML
    private void saveCourseData() {

        if (totalCreditField.getText().isEmpty() ||
                courseNameField.getText().isEmpty() ||
                courseCodeField.getText().isEmpty() ||
                courseCreditField.getText().isEmpty() ||
                gradeField.getText().isEmpty()) {
            warningLabel.setText("Fill everything correctly");
            return;
        } else {
            warningLabel.setText("Submitted Successfully!");
        }

        double totalCreditsInput;
        double courseCredit;
        try {
            totalCreditsInput = Double.parseDouble(totalCreditField.getText());
            courseCredit = Double.parseDouble(courseCreditField.getText());
        } catch (NumberFormatException e) {
            warningLabel.setText("Please enter valid numbers for credits.");
            return;
        }

        MyDataStore.total = totalCreditsInput;

        String courseName = courseNameField.getText();
        String courseCode = courseCodeField.getText();
        String teacher1 = teacher1Field.getText();
        String teacher2 = teacher2Field.getText();
        String grade = gradeField.getText().trim();

        double gradePoint;
        switch (grade.toUpperCase()) {
            case "A+": gradePoint = 4.0; break;
            case "A": gradePoint = 3.75; break;
            case "A-": gradePoint = 3.50; break;
            case "B+": gradePoint = 3.25; break;
            case "B": gradePoint = 3.0; break;
            case "B-": gradePoint = 2.75; break;
            case "C+": gradePoint = 2.5; break;
            case "C": gradePoint = 2.25; break;
            case "D": gradePoint = 2.0; break;
            default: gradePoint = 0.0;
        }

        if (gradePoint == 0.0) grade = "F";

        Pair<String, Double> gradePair = new Pair<>(grade.toUpperCase(), gradePoint);
        MyStudentData newStudent = new MyStudentData(courseName, courseCode, courseCredit, teacher1, teacher2, gradePair);

        MyDataStore.student.add(newStudent);
        MyDataStore.summations += courseCredit;

        if (Math.abs(MyDataStore.summations - MyDataStore.total) < 0.0001) {
            submitBtn.setDisable(false);
            addCourseBtn.setDisable(true);
        }

        courseListView.getItems().add(courseCode);

        courseNameField.clear();
        courseCodeField.clear();
        courseCreditField.clear();
        teacher1Field.clear();
        teacher2Field.clear();
        gradeField.clear();
    }

    @FXML
    private void submitResults(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("Award.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Result Sheet");
        scene.getStylesheets().add(GpaApp.class.getResource("style.css").toExternalForm());
        stage.show();
    }

    @FXML private Label resultLabel;
    @FXML private ListView<String> resultCourseName;
    @FXML private ListView<String> resultCourseCode;
    @FXML private ListView<String> resultCourseCredit;
    @FXML private ListView<String> resultTeacher1;
    @FXML private ListView<String> resultTeacher2;
    @FXML private ListView<String> resultGrade;
    @FXML private Button clearButton;
    @FXML private Label nameLbl;
    @FXML private Label codeLbl;
    @FXML private Label creditLbl;
    @FXML private Label teacher1Lbl;
    @FXML private Label teacher2Lbl;
    @FXML private Label gradeLbl;

    @FXML
    private void displayResults() {
        calculateBtn.setVisible(false);
        resultLabel.setText("Here Is The Result");

        resultCourseName.getItems().clear(); resultCourseName.setVisible(true);
        resultCourseCode.getItems().clear(); resultCourseCode.setVisible(true);
        resultCourseCredit.getItems().clear(); resultCourseCredit.setVisible(true);
        resultTeacher1.getItems().clear(); resultTeacher1.setVisible(true);
        resultTeacher2.getItems().clear(); resultTeacher2.setVisible(true);
        resultGrade.getItems().clear(); resultGrade.setVisible(true);
        clearButton.setVisible(true);
        nameLbl.setVisible(true); codeLbl.setVisible(true); creditLbl.setVisible(true);
        teacher1Lbl.setVisible(true); teacher2Lbl.setVisible(true); gradeLbl.setVisible(true);

        double gpa = 0.0;
        for (MyStudentData s : MyDataStore.student) {
            gpa += s.getCourseCredit() * s.getGradePair().getValue();
            resultCourseName.getItems().add(s.getCourseName());
            resultCourseCode.getItems().add(s.getCourseCode());
            resultTeacher1.getItems().add(s.getTeacher1());
            resultTeacher2.getItems().add(s.getTeacher2());
            resultCourseCredit.getItems().add(String.valueOf(s.getCourseCredit()));
            resultGrade.getItems().add(String.valueOf(s.getGradePair().getKey()));
        }

        gpa /= MyDataStore.summations;
        resultCourseCredit.getItems().add("Total = " + MyDataStore.summations);
        resultGrade.getItems().add("GPA = " + gpa);
    }

    @FXML private HBox deleteControls;
    @FXML private GridPane formGrid;
    @FXML private VBox listContainer;
    @FXML private HBox buttonBox;
    @FXML private TextField deleteCourseField;
    @FXML private Label deleteWarning;

    @FXML
    private void initiateDelete() {
        if(MyDataStore.summations == 0.0) {
            warningLabel.setText("No Course to Delete!");
        } else {
            warningLabel.setText("");
            deleteBox.setVisible(true);
            deleteControls.setVisible(true);
            formGrid.setVisible(false);
            listContainer.setVisible(false);
            buttonBox.setVisible(false);
        }
    }

    @FXML
    private void confirmDelete() {
        String code = deleteCourseField.getText();
        for (java.util.Iterator<MyStudentData> iterator = MyDataStore.student.iterator(); iterator.hasNext();) {
            MyStudentData s = iterator.next();
            if(s.getCourseCode().equals(code)) {
                MyDataStore.summations -= s.getCourseCredit();
                iterator.remove();
                deleteWarning.setText("Course " + code + " has been deleted!");
                if(Math.abs(MyDataStore.summations - MyDataStore.total) > 0.0001) {
                    submitBtn.setDisable(true);
                    addCourseBtn.setDisable(false);
                }
                return;
            }
        }
        deleteWarning.setText(code + " - No Such Course Found!");
    }

    @FXML
    private void cancelDelete() {
        deleteWarning.setText("");
        deleteBox.setVisible(false);
        deleteControls.setVisible(false);
        formGrid.setVisible(true);
        listContainer.setVisible(true);
        buttonBox.setVisible(true);
        courseListView.getItems().clear();
        for(MyStudentData s : MyDataStore.student) {
            courseListView.getItems().add(s.getCourseCode());
        }
    }
}



