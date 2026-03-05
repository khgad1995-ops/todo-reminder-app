package com.todoapp.controller;

import com.todoapp.dao.TaskDAO;
import com.todoapp.model.Status;
import com.todoapp.model.Task;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import com.todoapp.model.Priority;

public class MainController {

    @FXML private TableView<Task> taskTable;
    @FXML private TableColumn<Task, Number> idColumn;
    @FXML private TableColumn<Task, String> titleColumn;
    @FXML private TableColumn<Task, String> descriptionColumn;
    @FXML private TableColumn<Task, LocalDateTime> dueDateColumn;
    @FXML private TableColumn<Task, Priority> priorityColumn;
    @FXML private TableColumn<Task, Status> statusColumn;

    private TaskDAO taskDAO;
    private final ObservableList<Task> taskList = FXCollections.observableArrayList();

    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a");

    public void setTaskDAO(TaskDAO taskDAO) {
        this.taskDAO = taskDAO;
    }

    @FXML
    private void initialize() {
        // Due date column needs custom cell value factory to format LocalDateTime
        dueDateColumn.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        dueDateColumn.setCellFactory(col -> new TableCell<Task, LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.format(DISPLAY_FORMAT));
                }
            }
        });

        // Row factory for status-based coloring
        taskTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Task task, boolean empty) {
                super.updateItem(task, empty);
                getStyleClass().removeAll("row-overdue", "row-done", "row-in-progress");
                if (empty || task == null) {
                    return;
                }
                switch (task.getStatus()) {
                    case OVERDUE -> getStyleClass().add("row-overdue");
                    case DONE -> getStyleClass().add("row-done");
                    case IN_PROGRESS -> getStyleClass().add("row-in-progress");
                    default -> {}
                }
            }
        });

        taskTable.setItems(taskList);
    }

    public void loadTasks() {
        taskList.setAll(taskDAO.getAllTasks());
    }

    @FXML
    private void onAddTask() {
        Optional<Task> result = TaskDialogController.showDialog(null);
        result.ifPresent(task -> {
            taskDAO.insert(task);
            loadTasks();
        });
    }

    @FXML
    private void onEditTask() {
        Task selected = taskTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Please select a task to edit.");
            return;
        }
        Optional<Task> result = TaskDialogController.showDialog(selected);
        result.ifPresent(task -> {
            taskDAO.update(task);
            loadTasks();
        });
    }

    @FXML
    private void onDeleteTask() {
        Task selected = taskTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Please select a task to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete task \"" + selected.getTitle() + "\"?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Confirm Delete");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                taskDAO.delete(selected.getId());
                loadTasks();
            }
        });
    }

    @FXML
    private void onMarkDone() {
        Task selected = taskTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Please select a task to mark as done.");
            return;
        }
        selected.setStatus(Status.DONE);
        taskDAO.update(selected);
        loadTasks();
    }

    @FXML
    private void onRefresh() {
        taskDAO.markOverdueTasks();
        loadTasks();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
