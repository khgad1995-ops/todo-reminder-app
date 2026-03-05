package com.todoapp.model;

import javafx.beans.property.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Task {

    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty title = new SimpleStringProperty();
    private final StringProperty description = new SimpleStringProperty();
    private final ObjectProperty<LocalDateTime> dueDate = new SimpleObjectProperty<>();
    private final ObjectProperty<Priority> priority = new SimpleObjectProperty<>();
    private final ObjectProperty<Status> status = new SimpleObjectProperty<>();

    public Task() {
    }

    public Task(String title, String description, LocalDateTime dueDate, Priority priority, Status status) {
        setTitle(title);
        setDescription(description);
        setDueDate(dueDate);
        setPriority(priority);
        setStatus(status);
    }

    // id
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public IntegerProperty idProperty() { return id; }

    // title
    public String getTitle() { return title.get(); }
    public void setTitle(String title) { this.title.set(title); }
    public StringProperty titleProperty() { return title; }

    // description
    public String getDescription() { return description.get(); }
    public void setDescription(String description) { this.description.set(description); }
    public StringProperty descriptionProperty() { return description; }

    // dueDate
    public LocalDateTime getDueDate() { return dueDate.get(); }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate.set(dueDate); }
    public ObjectProperty<LocalDateTime> dueDateProperty() { return dueDate; }

    // priority
    public Priority getPriority() { return priority.get(); }
    public void setPriority(Priority priority) { this.priority.set(priority); }
    public ObjectProperty<Priority> priorityProperty() { return priority; }

    // status
    public Status getStatus() { return status.get(); }
    public void setStatus(Status status) { this.status.set(status); }
    public ObjectProperty<Status> statusProperty() { return status; }

    public String getDueDateString() {
        return dueDate.get() != null ? dueDate.get().format(FORMATTER) : "";
    }
}
