package com.remainder;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

// Project class as static inner class
public class ProjectReminderSystem extends Application {
    
    // Static inner class for Project
    public static class Project {
        private String projectName;
        private Date dueDate;
        private String description;
        private int priority;
        private boolean isCompleted;

        public Project(String projectName, Date dueDate, String description, int priority) {
            this.projectName = projectName;
            this.dueDate = dueDate;
            this.description = description;
            this.priority = priority;
            this.isCompleted = false;
        }

        // Getters
        public String getProjectName() { return projectName; }
        public Date getDueDate() { return dueDate; }
        public String getDescription() { return description; }
        public int getPriority() { return priority; }
        public boolean isCompleted() { return isCompleted; }
        
        // Setters
        public void setProjectName(String projectName) { this.projectName = projectName; }
        public void setDueDate(Date dueDate) { this.dueDate = dueDate; }
        public void setDescription(String description) { this.description = description; }
        public void setPriority(int priority) { this.priority = priority; }
        public void setCompleted(boolean completed) { isCompleted = completed; }

        // For table display
        public String getDueDateString() {
            return new SimpleDateFormat("dd-MM-yyyy").format(dueDate);
        }

        public String getPriorityString() {
            switch(priority) {
                case 1: return "High";
                case 2: return "Medium";
                case 3: return "Low";
                default: return "Medium";
            }
        }

        public String getStatus() {
            return isCompleted ? "Completed" : "Pending";
        }

        public long getDaysRemaining() {
            long diff = dueDate.getTime() - new Date().getTime();
            return diff / (1000 * 60 * 60 * 24);
        }
    }

    private ObservableList<Project> projects = FXCollections.observableArrayList();
    private TableView<Project> projectTable = new TableView<>();
    
    // Statistics labels for real-time updates
    private Label totalProjectsLabel = new Label("0");
    private Label pendingProjectsLabel = new Label("0");
    private Label completedProjectsLabel = new Label("0");
    private Label urgentProjectsLabel = new Label("0");

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Final Year Project Reminder System");
        
        createSampleData();
        setupUI(primaryStage);
    }

    private void setupUI(Stage primaryStage) {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(20));
        
        // Top section
        mainLayout.setTop(createHeaderSection());
        
        // Center section
        mainLayout.setCenter(createTableSection());
        
        // Bottom section
        mainLayout.setBottom(createStatsSection());
        
        Scene scene = new Scene(mainLayout, 1000, 650);
        primaryStage.setScene(scene);
        primaryStage.show();
        
        // Update statistics initially
        updateStatistics();
    }

    private VBox createHeaderSection() {
        VBox header = new VBox(15);
        header.setPadding(new Insets(15));
        header.setStyle("-fx-background-color: #2c3e50;");
        
        Label title = new Label("Final Year Project Reminder System");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");
        
        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER);
        
        Button addBtn = createButton("Add Project", "#27ae60");
        Button editBtn = createButton("Edit", "#3498db");
        Button completeBtn = createButton("Complete", "#f39c12");
        Button deleteBtn = createButton("Delete", "#e74c3c");
        Button refreshBtn = createButton("Refresh Stats", "#9b59b6");
        
        addBtn.setOnAction(e -> addProject());
        editBtn.setOnAction(e -> editProject());
        completeBtn.setOnAction(e -> completeProject());
        deleteBtn.setOnAction(e -> deleteProject());
        refreshBtn.setOnAction(e -> updateStatistics());
        
        buttons.getChildren().addAll(addBtn, editBtn, completeBtn, deleteBtn, refreshBtn);
        header.getChildren().addAll(title, buttons);
        
        return header;
    }

    private Button createButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: derive(" + color + ", -20%); -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;"));
        return btn;
    }

    private VBox createTableSection() {
        VBox tableSection = new VBox(10);
        tableSection.setPadding(new Insets(15));
        
        // Create table columns
        TableColumn<Project, String> nameCol = new TableColumn<>("Project Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("projectName"));
        nameCol.setPrefWidth(180);
        
        TableColumn<Project, String> dateCol = new TableColumn<>("Due Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("dueDateString"));
        dateCol.setPrefWidth(100);
        
        TableColumn<Project, String> priorityCol = new TableColumn<>("Priority");
        priorityCol.setCellValueFactory(new PropertyValueFactory<>("priorityString"));
        priorityCol.setPrefWidth(90);
        
        TableColumn<Project, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(90);
        
        TableColumn<Project, Long> daysCol = new TableColumn<>("Days Left");
        daysCol.setCellValueFactory(new PropertyValueFactory<>("daysRemaining"));
        daysCol.setPrefWidth(90);
        
        TableColumn<Project, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descCol.setPrefWidth(250);
        
        projectTable.getColumns().addAll(nameCol, dateCol, priorityCol, statusCol, daysCol, descCol);
        projectTable.setItems(projects);
        projectTable.setPrefHeight(400);
        
        // Add row styling
        projectTable.setRowFactory(tv -> new TableRow<Project>() {
            @Override
            protected void updateItem(Project project, boolean empty) {
                super.updateItem(project, empty);
                if (empty || project == null) {
                    setStyle("");
                } else {
                    if (project.isCompleted()) {
                        setStyle("-fx-background-color: #d4edda;"); // Green for completed
                    } else if (project.getDaysRemaining() <= 0) {
                        setStyle("-fx-background-color: #f8d7da; -fx-text-fill: #721c24;"); // Red for overdue
                    } else if (project.getDaysRemaining() <= 3) {
                        setStyle("-fx-background-color: #fff3cd;"); // Yellow for urgent
                    } else {
                        setStyle("");
                    }
                }
            }
        });
        
        tableSection.getChildren().add(projectTable);
        return tableSection;
    }

    private HBox createStatsSection() {
        HBox stats = new HBox(20);
        stats.setPadding(new Insets(20));
        stats.setAlignment(Pos.CENTER);
        stats.setStyle("-fx-background-color: #ecf0f1;");
        
        // Create stat boxes with updatable labels
        VBox totalBox = createStatBox("TOTAL PROJECTS", totalProjectsLabel, "#2980b9");
        VBox pendingBox = createStatBox("PENDING", pendingProjectsLabel, "#e67e22");
        VBox completedBox = createStatBox("COMPLETED", completedProjectsLabel, "#27ae60");
        VBox urgentBox = createStatBox("URGENT", urgentProjectsLabel, "#c0392b");
        
        stats.getChildren().addAll(totalBox, pendingBox, completedBox, urgentBox);
        
        return stats;
    }

    private VBox createStatBox(String title, Label valueLabel, String color) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(15));
        box.setStyle("-fx-background-color: white; -fx-border-color: " + color + "; -fx-border-width: 3; -fx-border-radius: 5;");
        
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: " + color + ";");
        
        valueLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        
        box.getChildren().addAll(titleLabel, valueLabel);
        return box;
    }
    
    // Method to update statistics in real-time
    private void updateStatistics() {
        long total = projects.size();
        long pending = projects.stream().filter(p -> !p.isCompleted()).count();
        long completed = projects.stream().filter(Project::isCompleted).count();
        long urgent = projects.stream().filter(p -> !p.isCompleted() && p.getDaysRemaining() <= 3).count();
        
        // Update the labels
        totalProjectsLabel.setText(String.valueOf(total));
        pendingProjectsLabel.setText(String.valueOf(pending));
        completedProjectsLabel.setText(String.valueOf(completed));
        urgentProjectsLabel.setText(String.valueOf(urgent));
        
        System.out.println("Statistics updated - Total: " + total + ", Pending: " + pending + 
                          ", Completed: " + completed + ", Urgent: " + urgent);
    }

    private void addProject() {
        Dialog<Project> dialog = new Dialog<>();
        dialog.setTitle("Add New Project");
        dialog.setHeaderText("Enter Project Details");

        ButtonType addButton = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        nameField.setPromptText("Enter project name");
        
        DatePicker datePicker = new DatePicker();
        datePicker.setValue(LocalDate.now().plusDays(7)); // Default: 1 week from now
        
        TextArea descArea = new TextArea();
        descArea.setPromptText("Enter project description");
        descArea.setPrefRowCount(3);
        
        ComboBox<String> priorityCombo = new ComboBox<>();
        priorityCombo.getItems().addAll("High", "Medium", "Low");
        priorityCombo.setValue("Medium");

        grid.add(new Label("Project Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Due Date:"), 0, 1);
        grid.add(datePicker, 1, 1);
        grid.add(new Label("Priority:"), 0, 2);
        grid.add(priorityCombo, 1, 2);
        grid.add(new Label("Description:"), 0, 3);
        grid.add(descArea, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButton) {
                String name = nameField.getText().trim();
                LocalDate dueDate = datePicker.getValue();
                String description = descArea.getText().trim();
                String priority = priorityCombo.getValue();

                if (name.isEmpty() || dueDate == null || description.isEmpty()) {
                    showAlert("Error", "Please fill in all fields!");
                    return null;
                }

                int priorityValue = priority.equals("High") ? 1 : priority.equals("Medium") ? 2 : 3;
                Date date = Date.from(dueDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
                
                return new Project(name, date, description, priorityValue);
            }
            return null;
        });

        Optional<Project> result = dialog.showAndWait();
        result.ifPresent(project -> {
            projects.add(project);
            updateStatistics(); // Update stats after adding
            showAlert("Success", "Project added successfully!\n\nStatistics updated automatically.");
        });
    }

    private void editProject() {
        Project selected = projectTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Information", "Please select a project to edit!");
            return;
        }
        
        // Create a simple edit dialog
        Dialog<Project> dialog = new Dialog<>();
        dialog.setTitle("Edit Project");
        dialog.setHeaderText("Edit Project: " + selected.getProjectName());

        ButtonType saveButton = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(selected.getProjectName());
        DatePicker datePicker = new DatePicker(selected.getDueDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
        TextArea descArea = new TextArea(selected.getDescription());
        descArea.setPrefRowCount(3);
        
        ComboBox<String> priorityCombo = new ComboBox<>();
        priorityCombo.getItems().addAll("High", "Medium", "Low");
        priorityCombo.setValue(selected.getPriorityString());

        CheckBox completedCheck = new CheckBox("Mark as Completed");
        completedCheck.setSelected(selected.isCompleted());

        grid.add(new Label("Project Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Due Date:"), 0, 1);
        grid.add(datePicker, 1, 1);
        grid.add(new Label("Priority:"), 0, 2);
        grid.add(priorityCombo, 1, 2);
        grid.add(new Label("Description:"), 0, 3);
        grid.add(descArea, 1, 3);
        grid.add(new Label("Status:"), 0, 4);
        grid.add(completedCheck, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButton) {
                String name = nameField.getText().trim();
                LocalDate dueDate = datePicker.getValue();
                String description = descArea.getText().trim();
                String priority = priorityCombo.getValue();

                if (name.isEmpty() || dueDate == null || description.isEmpty()) {
                    showAlert("Error", "Please fill in all fields!");
                    return null;
                }

                int priorityValue = priority.equals("High") ? 1 : priority.equals("Medium") ? 2 : 3;
                Date date = Date.from(dueDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
                
                // Update the project
                selected.setProjectName(name);
                selected.setDueDate(date);
                selected.setDescription(description);
                selected.setPriority(priorityValue);
                selected.setCompleted(completedCheck.isSelected());
                
                return selected;
            }
            return null;
        });

        Optional<Project> result = dialog.showAndWait();
        result.ifPresent(project -> {
            projectTable.refresh();
            updateStatistics(); // Update stats after editing
            showAlert("Success", "Project updated successfully!\n\nStatistics updated automatically.");
        });
    }

    private void completeProject() {
        Project selected = projectTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Information", "Please select a project to mark as complete!");
            return;
        }

        selected.setCompleted(true);
        projectTable.refresh();
        updateStatistics(); // Update stats after completing
        showAlert("Success", "Project marked as completed: " + selected.getProjectName() + 
                  "\n\nStatistics updated automatically.");
    }

    private void deleteProject() {
        Project selected = projectTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Information", "Please select a project to delete!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Project");
        confirm.setContentText("Are you sure you want to delete:\n" + selected.getProjectName() + "?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            projects.remove(selected);
            updateStatistics(); // Update stats after deleting
            showAlert("Success", "Project deleted successfully!\n\nStatistics updated automatically.");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void createSampleData() {
        Calendar cal = Calendar.getInstance();
        
        // Project 1 - Due in 2 days
        cal.add(Calendar.DAY_OF_YEAR, 2);
        projects.add(new Project("Library Management System", cal.getTime(), 
            "Develop a complete library system with book tracking, member management, and reporting features", 1));
        
        // Project 2 - Due in 5 days
        cal.add(Calendar.DAY_OF_YEAR, 3);
        projects.add(new Project("E-commerce Website", cal.getTime(), 
            "Create online shopping platform with product catalog, cart, and payment integration", 2));
        
        // Project 3 - Due in 10 days
        cal.add(Calendar.DAY_OF_YEAR, 5);
        projects.add(new Project("Student Portal", cal.getTime(), 
            "Build comprehensive student information system with course registration", 1));
        
        // Project 4 - Completed
        cal.add(Calendar.DAY_OF_YEAR, -20);
        Project completed = new Project("Task Manager App", cal.getTime(), 
            "Simple task management application with basic CRUD operations", 3);
        completed.setCompleted(true);
        projects.add(completed);
        
        // Project 5 - Overdue
        cal.add(Calendar.DAY_OF_YEAR, -5);
        projects.add(new Project("Weather App", cal.getTime(), 
            "Mobile weather application with location-based forecasts", 2));
    }
}