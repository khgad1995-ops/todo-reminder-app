package com.todoapp;

import com.todoapp.controller.MainController;
import com.todoapp.dao.DatabaseManager;
import com.todoapp.dao.TaskDAO;
import com.todoapp.service.ReminderService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    private ReminderService reminderService;

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Initialize database and DAO
        DatabaseManager.getInstance();
        TaskDAO taskDAO = new TaskDAO();

        // Load FXML
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/todoapp/view/main-view.fxml"));
        Parent root = loader.load();

        // Wire controller
        MainController controller = loader.getController();
        controller.setTaskDAO(taskDAO);
        controller.loadTasks();

        // Start reminder service
        reminderService = new ReminderService(taskDAO);
        reminderService.setOnOverdueDetected(controller::loadTasks);
        reminderService.start();

        // Set up scene
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/com/todoapp/css/styles.css").toExternalForm());

        primaryStage.setTitle("Todo List with Reminder");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(700);
        primaryStage.setMinHeight(400);
        primaryStage.show();
    }

    @Override
    public void stop() {
        if (reminderService != null) {
            reminderService.stop();
        }
        DatabaseManager.getInstance().close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
