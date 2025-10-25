package com.example.scheduler;

import com.example.scheduler.controller.TaskController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main application class for Smart Task Scheduler.
 * Initializes JavaFX UI and loads FXML.
 */
public class Main extends Application {
    
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    @Override
    public void start(Stage primaryStage) {
        try {
            // Load FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main.fxml"));
            Parent root = loader.load();

            // Get controller and initialize
            TaskController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            // Setup scene
            Scene scene = new Scene(root, 900, 600);
            scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

            // Setup stage
            primaryStage.setTitle("Smart Task Scheduler");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(500);
            primaryStage.show();

            logger.info("Application started successfully");

        } catch (Exception e) {
            logger.error("Error starting application", e);
            e.printStackTrace();
        }
    }

    @Override
    public void stop() {
        logger.info("Application shutting down");
        // Cleanup resources
        System.exit(0);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
