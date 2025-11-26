module com.example.gpacalculator {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.google.gson;

    opens com.example.gpacalculator to javafx.fxml;
    opens com.example.gpacalculator.model to com.google.gson;
    exports com.example.gpacalculator;
    exports com.example.gpacalculator.model;
    exports com.example.gpacalculator.database;
    exports com.example.gpacalculator.util;
}