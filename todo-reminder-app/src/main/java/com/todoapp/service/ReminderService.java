package com.todoapp.service;

import com.todoapp.dao.TaskDAO;
import javafx.application.Platform;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ReminderService {

    private final ScheduledExecutorService scheduler;
    private final TaskDAO taskDAO;
    private Runnable onOverdueDetected;

    public ReminderService(TaskDAO taskDAO) {
        this.taskDAO = taskDAO;
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "reminder-thread");
            t.setDaemon(true);
            return t;
        });
    }

    public void setOnOverdueDetected(Runnable callback) {
        this.onOverdueDetected = callback;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                int updated = taskDAO.markOverdueTasks();
                if (updated > 0 && onOverdueDetected != null) {
                    Platform.runLater(onOverdueDetected);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 0, 1, TimeUnit.MINUTES);
    }

    public void stop() {
        scheduler.shutdownNow();
    }
}
