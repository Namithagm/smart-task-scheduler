package com.example.scheduler.controller;

import com.example.scheduler.model.Priority;
import com.example.scheduler.model.Task;
import com.example.scheduler.service.TaskService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * JavaFX controller for task management UI.
 */
public class TaskController {
    
    private static final Logger logger = LoggerFactory.getLogger(TaskController.class);
    
    @FXML private TableView<Task> taskTable;
    @FXML private TableColumn<Task, String> titleColumn;
    @FXML private TableColumn<Task, String> descriptionColumn;
    @FXML private TableColumn<Task, Priority> priorityColumn;
    @FXML private TableColumn<Task, String> deadlineColumn;
    @FXML private TableColumn<Task, Boolean> completedColumn;
    
    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;
    @FXML private ComboBox<Priority> priorityCombo;
    @FXML private DatePicker deadlineDatePicker;
    @FXML private Spinner<Integer> hourSpinner;
    @FXML private Spinner<Integer> minuteSpinner;
    
    @FXML private ComboBox<String> filterCombo;
    @FXML private Label statsLabel;
    
    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button clearButton;
    
    private TaskService taskService;
    private ObservableList<Task> taskList;
    private Task selectedTask;
    private Stage primaryStage;

    @FXML
    public void initialize() {
        logger.info("Initializing TaskController");
        
        // Initialize service
        taskService = new TaskService();
        taskList = FXCollections.observableArrayList();
        
        // Setup table columns
        setupTableColumns();
        
        // Setup input controls
        setupInputControls();
        
        // Setup filter combo
        setupFilterCombo();
        
        // Load tasks
        refreshTaskTable();
        
        // Setup button handlers
        setupButtonHandlers();
        
        // Setup table selection listener
        taskTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    selectedTask = newSelection;
                    populateFields(newSelection);
                }
            }
        );
        
        logger.info("TaskController initialized successfully");
    }

    private void setupTableColumns() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        priorityColumn.setCellValueFactory(new PropertyValueFactory<>("priority"));
        deadlineColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getFormattedDeadline())
        );
        
        // Custom cell factory for completed checkbox
        completedColumn.setCellValueFactory(new PropertyValueFactory<>("completed"));
        completedColumn.setCellFactory(col -> new TableCell<Task, Boolean>() {
            private final CheckBox checkBox = new CheckBox();
            
            {
                checkBox.setOnAction(e -> {
                    Task task = getTableView().getItems().get(getIndex());
                    taskService.markTaskCompleted(task.getId(), checkBox.isSelected());
                    refreshTaskTable();
                });
            }
            
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    checkBox.setSelected(item != null && item);
                    setGraphic(checkBox);
                }
            }
        });
        
        taskTable.setItems(taskList);
    }

    private void setupInputControls() {
        // Priority combo
        priorityCombo.setItems(FXCollections.observableArrayList(Priority.values()));
        priorityCombo.setValue(Priority.MEDIUM);
        
        // Time spinners
        SpinnerValueFactory<Integer> hourFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, 12);
        SpinnerValueFactory<Integer> minuteFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 59, 0);
        hourSpinner.setValueFactory(hourFactory);
        minuteSpinner.setValueFactory(minuteFactory);
        
        // Default deadline to today
        deadlineDatePicker.setValue(LocalDate.now());
    }

    private void setupFilterCombo() {
        filterCombo.setItems(FXCollections.observableArrayList(
            "All Tasks",
            "Today's Tasks",
            "High Priority",
            "Upcoming (7 days)",
            "Overdue",
            "Completed"
        ));
        filterCombo.setValue("All Tasks");
        filterCombo.setOnAction(e -> applyFilter());
    }

    private void setupButtonHandlers() {
        addButton.setOnAction(e -> handleAddTask());
        updateButton.setOnAction(e -> handleUpdateTask());
        deleteButton.setOnAction(e -> handleDeleteTask());
        clearButton.setOnAction(e -> handleClearFields());
    }

    @FXML
    private void handleAddTask() {
        try {
            Task task = createTaskFromInput();
            taskService.addTask(task);
            refreshTaskTable();
            handleClearFields();
            showInfo("Task added successfully!");
        } catch (Exception e) {
            showError("Error adding task: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdateTask() {
        if (selectedTask == null) {
            showWarning("Please select a task to update");
            return;
        }
        
        try {
            Task updatedTask = createTaskFromInput();
            updatedTask.setId(selectedTask.getId());
            updatedTask.setCompleted(selectedTask.isCompleted());
            
            taskService.updateTask(updatedTask);
            refreshTaskTable();
            handleClearFields();
            showInfo("Task updated successfully!");
        } catch (Exception e) {
            showError("Error updating task: " + e.getMessage());
        }
    }

    @FXML
    private void handleDeleteTask() {
        if (selectedTask == null) {
            showWarning("Please select a task to delete");
            return;
        }
        
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Delete");
        confirmAlert.setHeaderText("Delete Task");
        confirmAlert.setContentText("Are you sure you want to delete this task?");
        
        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            taskService.deleteTask(selectedTask.getId());
            refreshTaskTable();
            handleClearFields();
            showInfo("Task deleted successfully!");
        }
    }

    @FXML
    private void handleClearFields() {
        titleField.clear();
        descriptionArea.clear();
        priorityCombo.setValue(Priority.MEDIUM);
        deadlineDatePicker.setValue(LocalDate.now());
        hourSpinner.getValueFactory().setValue(12);
        minuteSpinner.getValueFactory().setValue(0);
        selectedTask = null;
        taskTable.getSelectionModel().clearSelection();
    }

    private Task createTaskFromInput() {
        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        Priority priority = priorityCombo.getValue();
        
        if (title.isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be empty");
        }
        
        LocalDate date = deadlineDatePicker.getValue();
        LocalTime time = LocalTime.of(hourSpinner.getValue(), minuteSpinner.getValue());
        LocalDateTime deadline = LocalDateTime.of(date, time);
        
        return new Task(title, description, priority, deadline);
    }

    private void populateFields(Task task) {
        titleField.setText(task.getTitle());
        descriptionArea.setText(task.getDescription());
        priorityCombo.setValue(task.getPriority());
        
        if (task.getDeadline() != null) {
            deadlineDatePicker.setValue(task.getDeadline().toLocalDate());
            hourSpinner.getValueFactory().setValue(task.getDeadline().getHour());
            minuteSpinner.getValueFactory().setValue(task.getDeadline().getMinute());
        }
    }

    private void applyFilter() {
        String filter = filterCombo.getValue();
        List<Task> filteredTasks;
        
        switch (filter) {
            case "Today's Tasks":
                filteredTasks = taskService.getTodaysTasks();
                break;
            case "High Priority":
                filteredTasks = taskService.getHighPriorityTasks();
                break;
            case "Upcoming (7 days)":
                filteredTasks = taskService.getUpcomingTasks();
                break;
            case "Overdue":
                filteredTasks = taskService.getOverdueTasks();
                break;
            case "Completed":
                filteredTasks = taskService.getCompletedTasks();
                break;
            default:
                filteredTasks = taskService.getAllTasks();
        }
        
        taskList.setAll(filteredTasks);
        updateStatistics();
    }

    private void refreshTaskTable() {
        applyFilter();
    }

    private void updateStatistics() {
        Platform.runLater(() -> {
            statsLabel.setText(taskService.getStatistics());
        });
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    // Utility alert methods
    private void showInfo(String message) {
        showAlert(Alert.AlertType.INFORMATION, "Success", message);
    }

    private void showWarning(String message) {
        showAlert(Alert.AlertType.WARNING, "Warning", message);
    }

    private void showError(String message) {
        showAlert(Alert.AlertType.ERROR, "Error", message);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(type);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}
