package com.example.gpacalculator;

import com.example.gpacalculator.database.DatabaseConnection;
import com.example.gpacalculator.util.ConcurrencyUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class GpaApp extends Application {
    @Override
    public void start(Stage primaryStage) throws IOException {
        // Initialize database on startup
        DatabaseConnection.initializeDatabase();
        
        FXMLLoader loader = new FXMLLoader(GpaApp.class.getResource("hello-view.fxml"));
        Scene mainScene = new Scene(loader.load());
        mainScene.getStylesheets().add(GpaApp.class.getResource("style.css").toExternalForm());
        primaryStage.setTitle("GPA Calculator");
        primaryStage.setScene(mainScene);
        
        // Handle application close event
        primaryStage.setOnCloseRequest(event -> {
            DatabaseConnection.closeConnection();
            ConcurrencyUtil.shutdown();
        });
        
        primaryStage.show();
    }
}
