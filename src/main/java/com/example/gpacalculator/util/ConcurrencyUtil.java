package com.example.gpacalculator.util;

import javafx.application.Platform;
import javafx.concurrent.Task;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Concurrency Utility for Background Database Operations
 * Prevents UI freezing during database operations
 */
public class ConcurrencyUtil {
    
    // Thread pool for background tasks
    private static final ExecutorService executor = Executors.newFixedThreadPool(4);
    
    /**
     * Execute a task in background thread and update UI on completion
     * 
     * @param backgroundTask The task to run in background
     * @param onSuccess Callback to run on UI thread when successful
     * @param onFailure Callback to run on UI thread when failed
     */
    public static <T> void executeAsync(
            Task<T> task,
            Consumer<T> onSuccess,
            Consumer<Throwable> onFailure) {
        
        task.setOnSucceeded(event -> {
            if (onSuccess != null) {
                Platform.runLater(() -> onSuccess.accept(task.getValue()));
            }
        });
        
        task.setOnFailed(event -> {
            if (onFailure != null) {
                Platform.runLater(() -> onFailure.accept(task.getException()));
            }
        });
        
        executor.submit(task);
    }
    
    /**
     * Execute a simple background operation
     */
    public static void runAsync(Runnable backgroundTask, Runnable onComplete) {
        Task<Void> task = new Task<Void>() {
            @Override
            protected Void call() {
                backgroundTask.run();
                return null;
            }
        };
        
        if (onComplete != null) {
            task.setOnSucceeded(event -> Platform.runLater(onComplete));
        }
        
        executor.submit(task);
    }
    
    /**
     * Shutdown the executor service (call this when application closes)
     */
    public static void shutdown() {
        executor.shutdown();
        System.out.println("Executor service shut down.");
    }
}
