package com.example.gpacalculator.database;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Database Configuration Manager
 * Stores and retrieves database connection properties
 */
public class DatabaseConfig {
    private static final String CONFIG_FILE = "database.properties";
    private static Properties properties = new Properties();
    
    // Default configuration
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/gpa_calculator";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";
    private static final String DEFAULT_DRIVER = "com.mysql.cj.jdbc.Driver";
    
    static {
        loadConfig();
    }
    
    /**
     * Load configuration from properties file or use defaults
     */
    private static void loadConfig() {
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            properties.load(fis);
        } catch (IOException e) {
            // If file doesn't exist, use default values
            properties.setProperty("db.url", DEFAULT_URL);
            properties.setProperty("db.user", DEFAULT_USER);
            properties.setProperty("db.password", DEFAULT_PASSWORD);
            properties.setProperty("db.driver", DEFAULT_DRIVER);
            saveConfig(); // Save default config
        }
    }
    
    /**
     * Save configuration to properties file
     */
    public static void saveConfig() {
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            properties.store(fos, "Database Configuration for GPA Calculator");
        } catch (IOException e) {
            System.err.println("Failed to save database configuration: " + e.getMessage());
        }
    }
    
    public static String getUrl() {
        return properties.getProperty("db.url", DEFAULT_URL);
    }
    
    public static String getUser() {
        return properties.getProperty("db.user", DEFAULT_USER);
    }
    
    public static String getPassword() {
        return properties.getProperty("db.password", DEFAULT_PASSWORD);
    }
    
    public static String getDriver() {
        return properties.getProperty("db.driver", DEFAULT_DRIVER);
    }
    
    public static void setUrl(String url) {
        properties.setProperty("db.url", url);
    }
    
    public static void setUser(String user) {
        properties.setProperty("db.user", user);
    }
    
    public static void setPassword(String password) {
        properties.setProperty("db.password", password);
    }
}
