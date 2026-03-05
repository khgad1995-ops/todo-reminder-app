package com.todoapp.controller;

import com.todoapp.model.Priority;
import com.todoapp.model.Status;
import com.todoapp.model.Task;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;

public class TaskDialogController {

    @FXML private Label headerLabel;
    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;
    @FXML private DatePicker dueDatePicker;
    @FXML private TextField dueTimeField;
    @FXML private ComboBox<Priority> priorityCombo;
    @FXML private ComboBox<Status> statusCombo;

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("hh:mm a");

    @FXML
    private void initialize() {
        priorityCombo.setItems(FXCollections.observableArrayList(Priority.values()));
        statusCombo.setItems(FXCollections.observableArrayList(Status.values()));
        priorityCombo.setValue(Priority.MEDIUM);
        statusCombo.setValue(Status.PENDING);
        dueDatePicker.setValue(LocalDate.now());
        dueTimeField.setText("12:00 PM");
    }

    private void populateFromTask(Task task) {
        headerLabel.setText("Edit Task");
        titleField.setText(task.getTitle());
        descriptionArea.setText(task.getDescription());
        dueDatePicker.setValue(task.getDueDate().toLocalDate());
        dueTimeField.setText(task.getDueDate().toLocalTime().format(TIME_FORMAT));
        priorityCombo.setValue(task.getPriority());
        statusCombo.setValue(task.getStatus());
    }

    private boolean validate() {
        if (titleField.getText() == null || titleField.getText().trim().isEmpty()) {
            showError("Title is required.");
            return false;
        }
        if (dueDatePicker.getValue() == null) {
            showError("Due date is required.");
            return false;
        }
        try {
            LocalTime.parse(dueTimeField.getText().trim(), TIME_FORMAT);
        } catch (DateTimeParseException e) {
            showError("Invalid time format. Use hh:mm AM/PM (e.g. 02:30 PM).");
            return false;
        }
        if (priorityCombo.getValue() == null) {
            showError("Priority is required.");
            return false;
        }
        if (statusCombo.getValue() == null) {
            showError("Status is required.");
            return false;
        }
        return true;
    }

    private Task buildTask() {
        LocalDate date = dueDatePicker.getValue();
        LocalTime time = LocalTime.parse(dueTimeField.getText().trim(), TIME_FORMAT);
        LocalDateTime dueDateTime = LocalDateTime.of(date, time);

        Task task = new Task();
        task.setTitle(titleField.getText().trim());
        task.setDescription(descriptionArea.getText() != null ? descriptionArea.getText().trim() : "");
        task.setDueDate(dueDateTime);
        task.setPriority(priorityCombo.getValue());
        task.setStatus(statusCombo.getValue());
        return task;
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText("Validation Error");
        alert.showAndWait();
    }

    /**
     * Shows the task dialog. Pass null for Add mode, or an existing Task for Edit mode.
     * Returns the resulting Task, or empty if cancelled.
     */
    public static Optional<Task> showDialog(Task existingTask) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    TaskDialogController.class.getResource("/com/todoapp/view/task-dialog.fxml"));
            DialogPane pane = loader.load();
            TaskDialogController controller = loader.getController();

            if (existingTask != null) {
                controller.populateFromTask(existingTask);
            }

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(pane);
            dialog.setTitle(existingTask == null ? "Add Task" : "Edit Task");

            Optional<ButtonType> result = dialog.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                if (!controller.validate()) {
                    return Optional.empty();
                }
                Task task = controller.buildTask();
                if (existingTask != null) {
                    task.setId(existingTask.getId());
                }
                return Optional.of(task);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }
}
