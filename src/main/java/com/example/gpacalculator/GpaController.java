
package com.example.gpacalculator;

import com.example.gpacalculator.database.StudentDAO;
import com.example.gpacalculator.model.Student;
import com.example.gpacalculator.util.ConcurrencyUtil;
import com.example.gpacalculator.util.JsonUtil;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import javafx.util.Pair;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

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
    
    // New fields for database integration
    @FXML private TextField studentRollField;
    @FXML private TextField studentNameField;
    @FXML private Label dbStatusLabel;
    
    // Home page database fields
    @FXML private TextField homeRollField;
    @FXML private TextField homeNameField;
    @FXML private Label homeDbStatusLabel;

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
    @FXML private GridPane resultGrid;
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
        
        // Show the result grid
        if (resultGrid != null) {
            resultGrid.setVisible(true);
        }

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
    
    // ==================== DATABASE OPERATIONS ====================
    
    /**
     * Save student record to database after GPA calculation
     * Works with both home page and results page fields (Observable properties)
     */
    @FXML
    private void saveToDatabase() {
        // Check which page we're on and get values accordingly
        String roll = "";
        String name = "";
        Label statusLabel = null;
        
        // Try home page fields first
        if (homeRollField != null && homeNameField != null) {
            roll = homeRollField.getText().trim();
            name = homeNameField.getText().trim();
            statusLabel = homeDbStatusLabel;
        }
        // If not on home page, try results page fields
        else if (studentRollField != null && studentNameField != null) {
            roll = studentRollField.getText().trim();
            name = studentNameField.getText().trim();
            statusLabel = dbStatusLabel;
        }
        
        if (roll.isEmpty()) {
            showAlert("Input Error", "Please enter student roll number!", Alert.AlertType.ERROR);
            return;
        }
        
        if (name.isEmpty()) {
            showAlert("Input Error", "Please enter student name!", Alert.AlertType.ERROR);
            return;
        }
        
        // Calculate GPA from courses
        double calculatedGpa = 0.0;
        double totalCredits = 0.0;
        
        if (MyDataStore.summations > 0 && MyDataStore.student.size() > 0) {
            // Calculate GPA from added courses
            for (MyStudentData s : MyDataStore.student) {
                calculatedGpa += s.getCourseCredit() * s.getGradePair().getValue();
            }
            calculatedGpa /= MyDataStore.summations;
            totalCredits = MyDataStore.summations;
        } else {
            // No courses added - shouldn't happen on results page
            showAlert("No Data", "Please calculate GPA first by adding courses!\n\nSteps:\n1. Click 'Start'\n2. Add courses\n3. Submit to see results\n4. Then save", Alert.AlertType.WARNING);
            return;
        }
        
        final double gpa = calculatedGpa;
        final double credits = totalCredits;
        final String finalRoll = roll;
        final String finalName = name;
        
        // Create Student with Observable properties
        Student student = new Student(roll, name, gpa, credits);
        
        // Update status
        final Label finalStatusLabel = statusLabel;
        if (finalStatusLabel != null) {
            finalStatusLabel.setText("⏳ Saving...");
            finalStatusLabel.setStyle("-fx-text-fill: orange;");
        }
        
        // Use concurrency to save in background
        Task<Boolean> saveTask = new Task<Boolean>() {
            @Override
            protected Boolean call() {
                try {
                    if (StudentDAO.studentExists(finalRoll)) {
                        return StudentDAO.updateStudent(student);
                    } else {
                        return StudentDAO.insertStudent(student);
                    }
                } catch (Exception e) {
                    throw new RuntimeException("Database Error: " + e.getMessage() + 
                        "\n\nPlease ensure:\n1. MySQL is running\n2. Database 'gpa_calculator' exists\n3. Check database.properties file", e);
                }
            }
        };
        
        ConcurrencyUtil.executeAsync(
            saveTask,
            success -> {
                if (success) {
                    if (finalStatusLabel != null) {
                        String mode = com.example.gpacalculator.database.InMemoryStorage.isFallbackMode() 
                                      ? " (File Storage)" : "";
                        finalStatusLabel.setText("✓ Saved Successfully" + mode);
                        finalStatusLabel.setStyle("-fx-text-fill: #00FF00;");
                    }
                    showAlert("Success", "Student record saved successfully!\n\nRoll: " + finalRoll + 
                             "\nName: " + finalName +
                             "\nCGPA: " + String.format("%.2f", gpa) +
                             "\nTotal Credits: " + String.format("%.1f", credits), 
                             Alert.AlertType.INFORMATION);
                } else {
                    if (finalStatusLabel != null) {
                        finalStatusLabel.setText("✗ Save Failed");
                        finalStatusLabel.setStyle("-fx-text-fill: red;");
                    }
                    showAlert("Error", "Failed to save student record!\n\nThe database operation returned false.", 
                             Alert.AlertType.ERROR);
                }
            },
            error -> {
                if (finalStatusLabel != null) {
                    finalStatusLabel.setText("✗ Database Error");
                    finalStatusLabel.setStyle("-fx-text-fill: red;");
                }
                showAlert("Database Connection Error", error.getMessage(), Alert.AlertType.ERROR);
            }
        );
    }
    
    /**
     * Load student record from database
     * Uses Observable properties from Student model
     */
    @FXML
    private void loadFromDatabase() {
        // Check which page we're on
        String roll = "";
        TextField nameField = null;
        Label statusLabel = null;
        
        // Try home page fields first
        if (homeRollField != null) {
            roll = homeRollField.getText().trim();
            nameField = homeNameField;
            statusLabel = homeDbStatusLabel;
        }
        // If not on home page, try results page fields
        else if (studentRollField != null) {
            roll = studentRollField.getText().trim();
            nameField = studentNameField;
            statusLabel = dbStatusLabel;
        }
        
        if (roll.isEmpty()) {
            showAlert("Input Error", "Please enter student roll number!", Alert.AlertType.ERROR);
            return;
        }
        
        final TextField finalNameField = nameField;
        final Label finalStatusLabel = statusLabel;
        final String finalRoll = roll;
        
        Task<Student> loadTask = new Task<Student>() {
            @Override
            protected Student call() {
                return StudentDAO.getStudentByRoll(finalRoll);
            }
        };
        
        ConcurrencyUtil.executeAsync(
            loadTask,
            student -> {
                if (student != null) {
                    // Use Observable property binding
                    if (finalNameField != null) finalNameField.setText(student.getName());
                    if (finalStatusLabel != null) {
                        finalStatusLabel.setText("✓ Loaded from Database");
                        finalStatusLabel.setStyle("-fx-text-fill: green;");
                    }
                    showAlert("Success", 
                             "Student: " + student.getName() + 
                             "\nRoll: " + student.getRoll() +
                             "\nCGPA: " + String.format("%.2f", student.getCgpa()) +
                             "\nTotal Credits: " + String.format("%.1f", student.getTotalCredit()),
                             Alert.AlertType.INFORMATION);
                } else {
                    if (finalStatusLabel != null) {
                        finalStatusLabel.setText("✗ Not Found");
                        finalStatusLabel.setStyle("-fx-text-fill: orange;");
                    }
                    showAlert("Not Found", "No student found with roll: " + finalRoll, Alert.AlertType.WARNING);
                }
            },
            error -> {
                if (finalStatusLabel != null) {
                    finalStatusLabel.setText("✗ Database Error");
                    finalStatusLabel.setStyle("-fx-text-fill: red;");
                }
                showAlert("Database Error", error.getMessage(), Alert.AlertType.ERROR);
            }
        );
    }
    
    /**
     * Delete student record from database
     * Uses Observable properties and concurrency
     */
    @FXML
    private void deleteFromDatabase() {
        // Check which page we're on
        String roll = "";
        TextField nameField = null;
        Label statusLabel = null;
        
        // Try home page fields first
        if (homeRollField != null) {
            roll = homeRollField.getText().trim();
            nameField = homeNameField;
            statusLabel = homeDbStatusLabel;
        }
        // If not on home page, try results page fields
        else if (studentRollField != null) {
            roll = studentRollField.getText().trim();
            nameField = studentNameField;
            statusLabel = dbStatusLabel;
        }
        
        if (roll.isEmpty()) {
            showAlert("Input Error", "Please enter student roll number!", Alert.AlertType.ERROR);
            return;
        }
        
        final String finalRoll = roll;
        final TextField finalNameField = nameField;
        final Label finalStatusLabel = statusLabel;
        
        // Confirm deletion
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Delete");
        confirmAlert.setHeaderText("Delete Student Record");
        confirmAlert.setContentText("Are you sure you want to delete student with roll: " + finalRoll + "?");
        
        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Task<Boolean> deleteTask = new Task<Boolean>() {
                @Override
                protected Boolean call() {
                    return StudentDAO.deleteStudent(finalRoll);
                }
            };
            
            ConcurrencyUtil.executeAsync(
                deleteTask,
                success -> {
                    if (success) {
                        if (finalStatusLabel != null) {
                            finalStatusLabel.setText("✓ Deleted from Database");
                            finalStatusLabel.setStyle("-fx-text-fill: green;");
                        }
                        showAlert("Success", "Student record deleted successfully!", Alert.AlertType.INFORMATION);
                        if (finalNameField != null) finalNameField.clear();
                    } else {
                        if (finalStatusLabel != null) {
                            finalStatusLabel.setText("✗ Delete Failed");
                            finalStatusLabel.setStyle("-fx-text-fill: red;");
                        }
                        showAlert("Error", "Failed to delete student record!", Alert.AlertType.ERROR);
                    }
                },
                error -> {
                    if (finalStatusLabel != null) {
                        finalStatusLabel.setText("✗ Database Error");
                        finalStatusLabel.setStyle("-fx-text-fill: red;");
                    }
                    showAlert("Database Error", error.getMessage(), Alert.AlertType.ERROR);
                }
            );
        }
    }
    
    /**
     * View all students from database
     */
    @FXML
    private void viewAllStudents() {
        Task<javafx.collections.ObservableList<Student>> viewTask = new Task<javafx.collections.ObservableList<Student>>() {
            @Override
            protected javafx.collections.ObservableList<Student> call() {
                return StudentDAO.getAllStudents();
            }
        };
        
        ConcurrencyUtil.executeAsync(
            viewTask,
            students -> {
                if (students.isEmpty()) {
                    showAlert("No Records", "No student records found in database.", Alert.AlertType.INFORMATION);
                } else {
                    StringBuilder sb = new StringBuilder();
                    sb.append("Total Students: ").append(students.size()).append("\n\n");
                    for (Student s : students) {
                        sb.append("Roll: ").append(s.getRoll())
                          .append(" | Name: ").append(s.getName())
                          .append(" | CGPA: ").append(String.format("%.2f", s.getCgpa()))
                          .append(" | Credits: ").append(String.format("%.1f", s.getTotalCredit()))
                          .append("\n");
                    }
                    
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("All Students");
                    alert.setHeaderText("Student Records from Database");
                    
                    TextArea textArea = new TextArea(sb.toString());
                    textArea.setEditable(false);
                    textArea.setWrapText(true);
                    textArea.setPrefSize(600, 400);
                    
                    alert.getDialogPane().setContent(textArea);
                    alert.showAndWait();
                }
            },
            error -> {
                showAlert("Database Error", error.getMessage(), Alert.AlertType.ERROR);
            }
        );
    }
    
    /**
    /**
     * Export data to JSON (Optional Feature)
     */
    @FXML
    private void exportToJson() {
        Task<javafx.collections.ObservableList<Student>> exportTask = new Task<javafx.collections.ObservableList<Student>>() {
            @Override
            protected javafx.collections.ObservableList<Student> call() {
                return StudentDAO.getAllStudents();
            }
        };
        
        ConcurrencyUtil.executeAsync(
            exportTask,
            students -> {
                if (students.isEmpty()) {
                    showAlert("No Data", "No student records to export.", Alert.AlertType.WARNING);
                    return;
                }
                
                FileChooser fileChooser = new FileChooser();
                fileChooser.setTitle("Save JSON File");
                fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("JSON Files", "*.json")
                );
                fileChooser.setInitialFileName("students_backup.json");
                
                File file = fileChooser.showSaveDialog(studentRollField.getScene().getWindow());
                if (file != null) {
                    if (JsonUtil.exportToJson(students, file.getAbsolutePath())) {
                        showAlert("Success", "Data exported successfully to:\n" + file.getAbsolutePath(), 
                                 Alert.AlertType.INFORMATION);
                    } else {
                        showAlert("Error", "Failed to export data!", Alert.AlertType.ERROR);
                    }
                }
            },
            error -> {
                showAlert("Database Error", error.getMessage(), Alert.AlertType.ERROR);
            }
        );
    }
    
    /**
     * Import data from JSON (Optional Feature)
     */
    @FXML
    private void importFromJson() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open JSON File");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("JSON Files", "*.json")
        );
        
        File file = fileChooser.showOpenDialog(studentRollField != null ? 
                                                studentRollField.getScene().getWindow() : null);
        if (file != null) {
            Task<Integer> importTask = new Task<Integer>() {
                @Override
                protected Integer call() {
                    List<Student> students = JsonUtil.importFromJson(file.getAbsolutePath());
                    int count = 0;
                    for (Student s : students) {
                        if (StudentDAO.studentExists(s.getRoll())) {
                            if (StudentDAO.updateStudent(s)) count++;
                        } else {
                            if (StudentDAO.insertStudent(s)) count++;
                        }
                    }
                    return count;
                }
            };
            
            ConcurrencyUtil.executeAsync(
                importTask,
                count -> {
                    showAlert("Success", "Imported " + count + " student records from:\n" + 
                             file.getAbsolutePath(), Alert.AlertType.INFORMATION);
                },
                error -> {
                    showAlert("Import Error", error.getMessage(), Alert.AlertType.ERROR);
                }
            );
        }
    }
    
    /**
     * Show alert dialog
     */
    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

