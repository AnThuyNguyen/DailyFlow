package dailyflow;

import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.Priority;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.ArrayList;
import java.util.HashMap;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.stage.Stage;

public class Controller implements Initializable {

    public Stage mainWindow;
    public LocalDate myDate;
    
    @FXML
    public Button dailyButton;

    @FXML
    public Label toDoLabelStatus;

    public File taskDB;
    public int TASK_COUNTER = 0;
    public File scheduleDB;
    public File habitDB;

    @FXML
    public VBox TodoVbox;

    @FXML
    public Label dateLabel;
    @FXML
    public DatePicker myDatePicker;

    @FXML
    public ChoiceBox<String> moodChoicebox;
    public String[] moods = {"I feel ...","Happy", "Neutral", "Tired", "Sad", "Bored", "Stressed", "Angry"};

    public Map<LocalDate, List<Task>> tasksByDate;
    public Map<LocalDate, String> moodByDate = new HashMap<>();
    
    public Stage stage;
    public Scene scene;
    public String root;

    public Map<LocalDate, Integer> waterIntakeByDate = new HashMap<>();

    @FXML
    public Button waterButton1;
    @FXML
    public Button waterButton2;
    @FXML
    public Button waterButton3;
    @FXML
    public Button waterButton4;
    @FXML
    public Button waterButton5;
    @FXML
    public Button waterButton6;
    @FXML
    public Button waterButton7;
    @FXML
    public Button waterButton8;

    public Image emptyImage;
    public Image drankImage;

    public void switchToMonthly(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/dailyflow/MONTHLY.fxml"));
        Parent root = loader.load();
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    public void switchToYearly(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/dailyflow/Year.fxml"));
        Parent root = loader.load();
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    public void switchToWeekly(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/dailyflow/Weekly.fxml"));
        Parent root = loader.load();
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }


    @FXML
    public void previousDayButton(ActionEvent event) {
        LocalDate currentDate = myDatePicker.getValue();
        LocalDate previousDate = currentDate.minusDays(1);
        myDatePicker.setValue(previousDate);

        // Update tasks for the new date
        updateTasksForDate(previousDate);
    }

    @FXML
    public void nextDayButton(ActionEvent event) {
        LocalDate currentDate = myDatePicker.getValue();
        LocalDate nextDate = currentDate.plusDays(1);
        myDatePicker.setValue(nextDate);

        // Update tasks for the new date
        updateTasksForDate(nextDate);
    }

    public void updateTasksForDate(LocalDate date) {
        List<Task> tasksForDate = getTasksForDate(date);

        // Sort tasks: priority tasks first, finished tasks last
        tasksForDate.sort((task1, task2) -> {
            if (task1.getStatus().equals("completed") && !task2.getStatus().equals("completed")) {
                return 1; // Move completed tasks to the bottom
            } else if (!task1.getStatus().equals("completed") && task2.getStatus().equals("completed")) {
                return -1; // Move non-completed tasks above completed tasks
            } else if (task1.isPriority() && !task2.isPriority()) {
                return -1; // Move priority tasks to the top
            } else if (!task1.isPriority() && task2.isPriority()) {
                return 1; // Move non-priority tasks below priority tasks
            }
            return 0; // Keep the order for tasks with the same status and priority
        });

        TodoVbox.getChildren().clear(); // Clear the panel before adding tasks

        for (Task task : tasksForDate) {
            // Create an HBox to hold the task and buttons
            HBox taskBox = new HBox(10); // 10 is the spacing between elements
            taskBox.setMaxWidth(400);
            taskBox.setAlignment(Pos.CENTER);

            // Load images for the buttons
            Image notStartedImage = new Image(getClass().getResourceAsStream("/task.png"));
            Image startedImage = new Image(getClass().getResourceAsStream("/started.png"));
            Image finishedImage = new Image(getClass().getResourceAsStream("/finished.png"));
            Image editImage = new Image(getClass().getResourceAsStream("/edit.png"));
            Image deleteImage = new Image(getClass().getResourceAsStream("/delete.png"));
            Image priorityImage = new Image(getClass().getResourceAsStream("/priority.png"));

            // Create a priority image view (only visible if the task is prioritized)
            ImageView priorityImageView = new ImageView(priorityImage);
            priorityImageView.setFitWidth(10);
            priorityImageView.setFitHeight(20);
            priorityImageView.setVisible(task.isPriority()); // Show only if the task is prioritized

            // Create a button to toggle the task status
            Button finishButton = new Button();
            ImageView taskImageView = new ImageView(task.getStatus().equals("completed") ? finishedImage : 
                                                    task.getStatus().equals("started") ? startedImage : notStartedImage);
            taskImageView.setFitWidth(20);
            taskImageView.setFitHeight(20);
            finishButton.setGraphic(taskImageView);

            // Create a label for the task name
            Label taskLabel = new Label(task.getContent());
            taskLabel.setMaxWidth(200);
            taskLabel.setStyle("-fx-alignment: center; -fx-text-alignment: center;"); // Center the text
            if (task.getStatus().equals("completed")) {
                taskLabel.setStyle("-fx-text-fill: gray;"); // Gray out the label if completed
            }

            finishButton.setOnAction(event -> {
                if (task.getStatus().equals("open")) {
                    task.setStatus("started");
                    taskImageView.setImage(startedImage);
                    taskLabel.setStyle(""); // Reset the label style
                } else if (task.getStatus().equals("started")) {
                    task.setStatus("completed");
                    taskImageView.setImage(finishedImage);
                    taskLabel.setStyle("-fx-text-fill: gray; -fx-strikethrough: true;"); // Cross out the label
                    priorityImageView.setVisible(false); // Hide the priority image when the task is completed
                } else {
                    task.setStatus("open");
                    taskImageView.setImage(notStartedImage);
                    taskLabel.setStyle(""); // Reset the label style
                    priorityImageView.setVisible(task.isPriority()); // Show the priority image if the task is still prioritized
                }
                saveAllTasksToFile(); // Save updated tasks to the file
                updateTasksForDate(date); // Refresh the UI
            });

            // Create an edit button
            Button editButton = new Button();
            ImageView editImageView = new ImageView(editImage);
            editImageView.setFitWidth(20);
            editImageView.setFitHeight(20);
            editButton.setGraphic(editImageView);

            editButton.setOnAction(event -> {
                // Create a TextField for editing the task content
                TextField editField = new TextField(task.getContent());
                editField.setMaxWidth(200);

                // Create a priority toggle button
                Button priorityButton = new Button();
                ImageView editPriorityImageView = new ImageView(task.isPriority() ? priorityImage : new Image(getClass().getResourceAsStream("/priorityNot.png")));
                editPriorityImageView.setFitWidth(10);
                editPriorityImageView.setFitHeight(20);
                priorityButton.setGraphic(editPriorityImageView);

                // Toggle priority on button click
                priorityButton.setOnAction(priorityEvent -> {
                    task.setPriority(!task.isPriority());
                    editPriorityImageView.setImage(task.isPriority() ? priorityImage : new Image(getClass().getResourceAsStream("/priorityNot.png")));
                });

                // Create a "Save" button
                Button saveEditButton = new Button("Save");
                saveEditButton.setOnAction(saveEvent -> {
                    String newContent = editField.getText().trim();
                    if (!newContent.isEmpty()) {
                        // Update the task content and priority
                        task.setContent(newContent);

                        // Save the updated tasks to the file
                        saveAllTasksToFile();

                        // Refresh the UI to reflect the changes
                        updateTasksForDate(date);
                    }
                });

                // Replace the taskBox contents with the priority image, text field, and save button
                taskBox.getChildren().setAll(priorityButton, editField, saveEditButton);
            });

            // Create a delete button
            Button deleteButton = new Button();
            ImageView deleteImageView = new ImageView(deleteImage);
            deleteImageView.setFitWidth(20);
            deleteImageView.setFitHeight(20);
            deleteButton.setGraphic(deleteImageView);

            deleteButton.setOnAction(event -> {
                // Remove the task from the tasksByDate map
                tasksByDate.get(date).remove(task);
            
                // If the date has no more tasks, remove the date entry from the map
                if (tasksByDate.get(date).isEmpty()) {
                    tasksByDate.remove(date);
                }
            
                // Save the updated tasks to the file
                saveAllTasksToFile();
            
                // Refresh the UI to reflect the changes
                updateTasksForDate(date);
            });

            // Add a spacer to push the edit and delete buttons to the right
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            // Add components to the HBox
            taskBox.getChildren().addAll(priorityImageView, finishButton, taskLabel, spacer, editButton, deleteButton);

            // Add the HBox to the VBox
            TodoVbox.getChildren().add(taskBox);
        }
    }

    public void loadTasksToPanel() {
        TodoVbox.getChildren().clear(); // Clear the panel before loading tasks
        tasksByDate = new HashMap<>(); // Reinitialize the map to avoid stale data

        try (BufferedReader reader = new BufferedReader(new FileReader(taskDB))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] contents = line.trim().split("#");
                if (contents.length == 4) { // Ensure the task format is correct
                    try {
                        LocalDate date = LocalDate.parse(contents[0]);
                        String content = contents[1];
                        boolean isPriority = Boolean.parseBoolean(contents[2]);
                        String status = contents[3];

                        Task task = new Task(date, content, isPriority, status);

                        // Add the task to the tasksByDate map
                        tasksByDate.putIfAbsent(date, new ArrayList<>());
                        tasksByDate.get(date).add(task);

                    } catch (Exception e) {
                        System.out.println("Error parsing task line: " + line);
                    }
                } else {
                    System.out.println("Skipping invalid task line: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading tasks: " + e.getMessage());
        }

        // Refresh the tasks for the currently selected date
        if (myDatePicker.getValue() != null) {
            updateTasksForDate(myDatePicker.getValue());
        }
    }

    public void getDate(ActionEvent e) {
        myDate = myDatePicker.getValue();
        if (myDate != null) {
            String monthAndDay = myDate.format(java.time.format.DateTimeFormatter.ofPattern("MMMM d"));
            String formattedDate = addOrdinalSuffix(monthAndDay);
            dateLabel.setText(formattedDate);

            // Check if a mood is already stored for the selected date
            if (moodByDate.containsKey(myDate)) {
                moodChoicebox.setValue(moodByDate.get(myDate)); // Set the stored mood
            } else {
                moodChoicebox.setValue("I feel ..."); // Set the default value
            }

            // Reinitialize water buttons for the selected date
            initializeWaterButtonsForDate(myDate);

            // Update tasks for the selected date
            updateTasksForDate(myDate);
        } else {
            dateLabel.setText("No date selected");
            TodoVbox.getChildren().clear(); // Clear the panel if no date is selected
        }
    }

    public List<Task> getTasksForDate(LocalDate selectedDate) {
        // Return an empty list if tasksByDate is null or no tasks exist for the selected date
        if (tasksByDate == null) {
            tasksByDate = new HashMap<>(); // Initialize the map if it's null
        }
        return tasksByDate.getOrDefault(selectedDate, new ArrayList<>());
    }

    public String addOrdinalSuffix(String monthAndDay) {
        String[] parts = monthAndDay.split(" ");
        int day = Integer.parseInt(parts[1]);
        String suffix;

        if (day >= 11 && day <= 13) {
            suffix = "th";
        } else {
            switch (day % 10) {
                case 1: suffix = "st"; break;
                case 2: suffix = "nd"; break;
                case 3: suffix = "rd"; break;
                default: suffix = "th"; break;
            }
        }

        return parts[0] + " " + day + suffix;
    }

    public void setMainWindow(Stage mainWindow) {
        this.mainWindow = mainWindow;
    }

    // public void yearButton(ActionEvent e){
    //     System.out.println("Year button clicked");
    // }
    // public void monthButton(ActionEvent e) {
    //     try {
    //         // Load the MONTHLY.fxml file
    //         FXMLLoader loader = new FXMLLoader(getClass().getResource("DailyFlow/src/MONTHLY.fxml"));
    //         Parent root = loader.load();

    //         // Get the current stage
    //         Stage stage = (Stage) myDatePicker.getScene().getWindow();

    //         // Set the new scene
    //         Scene scene = new Scene(root);
    //         stage.setScene(scene);
    //         stage.show();
    //     } catch (IOException ex) {
    //         System.out.println("Error loading MONTHLY.fxml: " + ex.getMessage());
    //     }
    // }

    // public void weekButton(ActionEvent e){
    //     System.out.println("Week button clicked");
    // }
    // public void dayButton(ActionEvent e){
    //     System.out.println("Day button clicked");
    // }


    public void addTask(String id, String content, String status, int mode) {
        LocalDate date = myDatePicker.getValue(); // Get the selected date
        boolean isPriority = status.equalsIgnoreCase("priority");

        String taskLine = date + "#" + content + "#" + isPriority + "#" + status;
        System.out.println("Adding new task: " + taskLine);

        if (content.length() > 40) {
            System.out.println("Task name should be less than 40 characters");
        } else {
            createEntry(taskLine); // Save the task to the file
           // toDoLabelStatus.setText("Task added!");
        }
    }

    public void addToDo(ActionEvent e) {
        // Create an HBox to hold the components
        for (Node node : TodoVbox.getChildren()) {
            if (node instanceof HBox && ((HBox) node).getChildren().stream().anyMatch(child -> child instanceof TextField)) {
                System.out.println("Task input box already exists. Ignoring duplicate click.");
                return; // Exit the method if a task input box is already present
            }
        }
        
        HBox taskBox = new HBox(10); // 10 is the spacing between elements
        taskBox.setMaxWidth(400);

        // Create the priority button
        Button priorityButton = new Button();
        final boolean[] isPriority = {false};

        // Load the priority images
        Image priorityImage = new Image(getClass().getResourceAsStream("/priority.png"));
        Image priorityNotImage = new Image(getClass().getResourceAsStream("/priorityNot.png"));
        ImageView priorityImageView = new ImageView(priorityNotImage); // Default to "not priority"
        priorityImageView.setFitWidth(10);
        priorityImageView.setFitHeight(20);
        priorityButton.setGraphic(priorityImageView);

        // Handle priority button click
        priorityButton.setOnAction(event -> {
            isPriority[0] = !isPriority[0];
            if (isPriority[0]) {
                priorityImageView.setImage(priorityImage); // Show the priority image
            } else {
                priorityImageView.setImage(priorityNotImage); // Show the "not priority" image
            }
        });

        // Create the text field for the task
        TextField txtTask = new TextField();
        txtTask.setPromptText("Enter your task here...");
        txtTask.setMaxWidth(200);

        // Create the finish button
        Button finishButton = new Button("Add");
        finishButton.setOnAction(event -> {
            String taskContent = txtTask.getText().trim();

            if (!taskContent.isEmpty()) {
                String priorityStatus = isPriority[0] ? "priority" : "normal";
                LocalDate selectedDate = myDatePicker.getValue();

                // Create a new task and add it to the tasksByDate map
                Task newTask = new Task(selectedDate, taskContent, isPriority[0], "open");
                tasksByDate.putIfAbsent(selectedDate, new ArrayList<>());
                tasksByDate.get(selectedDate).add(newTask);

                // Save the task to the file
                saveAllTasksToFile();

                // Refresh the panel for the selected date
                updateTasksForDate(selectedDate);

                // Remove the task creation box
                TodoVbox.getChildren().remove(taskBox);

                //toDoLabelStatus.setText("Task added!");
            } else {
                //toDoLabelStatus.setText("Task cannot be empty!");
            }
        });

        // Add components to the HBox in the desired order
        taskBox.getChildren().addAll(priorityButton, txtTask, finishButton);

        // Add the HBox to the VBox
        TodoVbox.getChildren().add(taskBox);

        // Add a listener to cancel the task when clicking outside the TextField
        TodoVbox.getScene().setOnMouseClicked(event -> {
            if (!txtTask.isFocused() && !priorityButton.isFocused() && !finishButton.isFocused()) {
                TodoVbox.getChildren().remove(taskBox);
                //toDoLabelStatus.setText("Task creation canceled.");
                TodoVbox.getScene().setOnMouseClicked(null); // Remove the listener after canceling
            }
        });
    }

    public void createEntry(String taskLine) {
        if (taskDB != null) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(taskDB, true))) {
                writer.write(taskLine);
                writer.newLine();
                System.out.println("Task saved: " + taskLine);
            } catch (IOException e) {
                System.out.println("Error writing to file: " + e.getMessage());
            }
        }
    }

    public void saveTaskToFile(LocalDate date, String content, boolean isPriority, String status) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(taskDB, true))) {
            String taskLine = date + "#" + content + "#" + isPriority + "#" + status;
            writer.write(taskLine);
            writer.newLine();
            System.out.println("Task saved: " + taskLine);
        } catch (IOException e) {
            System.out.println("Error saving task: " + e.getMessage());
        }
    }

    public void saveAllTasksToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(taskDB))) {
            for (LocalDate date : tasksByDate.keySet()) {
                for (Task task : tasksByDate.get(date)) {
                    String taskLine = date + "#" + task.getContent() + "#" + task.isPriority() + "#" + task.getStatus();
                    writer.write(taskLine);
                    writer.newLine();
                }
            }
            System.out.println("All tasks saved to file.");
        } catch (IOException e) {
            System.out.println("Error saving tasks: " + e.getMessage());
        }
    }

    public void saveMoodsToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("MoodTracker.txt"))) {
            for (Map.Entry<LocalDate, String> entry : moodByDate.entrySet()) {
                writer.write(entry.getKey() + "#" + entry.getValue());
                writer.newLine();
            }
            System.out.println("Moods saved to file.");
        } catch (IOException e) {
            System.out.println("Error saving moods: " + e.getMessage());
        }
    }

    public void loadMoodsFromFile() {
        File moodFile = new File("MoodTracker.txt");
        if (moodFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(moodFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split("#");
                    if (parts.length == 2) {
                        LocalDate date = LocalDate.parse(parts[0]);
                        String mood = parts[1];
                        moodByDate.put(date, mood);
                    }
                }
                System.out.println("Moods loaded from file.");
            } catch (IOException e) {
                System.out.println("Error loading moods: " + e.getMessage());
            }
        }
    }

    public void loadWaterIntakeFromFile() {
        File waterFile = new File("WaterIntake.txt");
        if (waterFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(waterFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split("#");
                    if (parts.length == 2) {
                        LocalDate date = LocalDate.parse(parts[0]);
                        int intake = Integer.parseInt(parts[1]);
                        waterIntakeByDate.put(date, intake);
                    }
                }
                System.out.println("Water intake loaded from file.");
            } catch (IOException e) {
                System.out.println("Error loading water intake: " + e.getMessage());
            }
        }
    }

    public void addSchedule(ActionEvent e){
        System.out.println("Add Schedule button clicked");
    }
    public void goToMonth(ActionEvent e) throws IOException{
        switchToMonthly(e);
    }
    public void waterDrank(ActionEvent e){
        System.out.println("Water Drank button clicked");
    }
    

    public void getMood(ActionEvent e) {
        String selectedMood = moodChoicebox.getValue();
        LocalDate selectedDate = myDatePicker.getValue();

        if (selectedMood == null || selectedMood.equals("I feel ...")) {
            moodChoicebox.setStyle("-fx-background-color: white;");
            moodByDate.remove(selectedDate); // Remove mood if no valid selection
        } else {
            // Save the mood for the selected date
            moodByDate.put(selectedDate, selectedMood);
            saveMoodsToFile();

            // Update the background color based on the mood
            switch (selectedMood) {
                case "Happy":
                    moodChoicebox.setStyle("-fx-background-color: rgb(53, 215, 177);");
                    break;
                case "Neutral":
                    moodChoicebox.setStyle("-fx-background-color: rgb(166, 208, 230);");
                    break;
                case "Tired":
                    moodChoicebox.setStyle("-fx-background-color: rgb(99, 147, 214);");
                    break;
                case "Sad":
                    moodChoicebox.setStyle("-fx-background-color: #9694FF;");
                    break;
                case "Bored":
                    moodChoicebox.setStyle("-fx-background-color: #A99AC8;");
                    break;
                case "Stressed":
                    moodChoicebox.setStyle("-fx-background-color: #FB8607;");
                    break;
                case "Angry":
                    moodChoicebox.setStyle("-fx-background-color: #FF5757;");
                    break;
            }
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Load the images once
        emptyImage = new Image(getClass().getResourceAsStream("/empty.png"));
        drankImage = new Image(getClass().getResourceAsStream("/drank.png"));

        // Load water intake data from file
        loadWaterIntakeFromFile();

        // Set the current date in the DatePicker
        LocalDate today = LocalDate.now();
        myDatePicker.setValue(today);

        // Initialize water buttons for the current date
        initializeWaterButtonsForDate(today);

         // Populate the moodChoicebox
         moodChoicebox.getItems().addAll(moods);

        // Check if a mood is already stored for today
        if (moodByDate.containsKey(today)) {
            moodChoicebox.setValue(moodByDate.get(today)); // Set the stored mood
        } else {
            moodChoicebox.setValue("I feel ..."); // Set the default value
        }

        // Set the action for when a mood is selected
        moodChoicebox.setOnAction(this::getMood);

        // Load moods from file
        loadMoodsFromFile();

        // Update the date label
        String monthAndDay = today.format(java.time.format.DateTimeFormatter.ofPattern("MMMM d"));
        String formattedDate = addOrdinalSuffix(monthAndDay);
        dateLabel.setText(formattedDate);

        // Set the action for when a date is selected
        myDatePicker.setOnAction(this::getDate);


        // Ensure the ToDo.txt file exists
        openOrCreateFile("ToDo.txt");

        // Load tasks from the file into the TodoVbox
        loadTasksToPanel();

        // Load water intake from file
        loadWaterIntakeFromFile();

        // Set the dailyButton to yellow, disable it, and style it with a black border and font
        dailyButton.setStyle("-fx-background-color: #FFB70B; ");
    }

    public void initializeWaterButtonsForDate(LocalDate date) {
        initializeWaterButton(waterButton1, date);
        initializeWaterButton(waterButton2, date);
        initializeWaterButton(waterButton3, date);
        initializeWaterButton(waterButton4, date);
        initializeWaterButton(waterButton5, date);
        initializeWaterButton(waterButton6, date);
        initializeWaterButton(waterButton7, date);
        initializeWaterButton(waterButton8, date);
    }

    public void openOrCreateFile(String path) {
        taskDB = new File(path);
        try {
            if (!taskDB.exists()) {
                if (taskDB.createNewFile()) {
                    System.out.println("File created successfully: " + taskDB.getAbsolutePath());
                } else {
                    System.out.println("Failed to create the file.");
                }
            } else {
                System.out.println("File already exists: " + taskDB.getAbsolutePath());
            }
        } catch (IOException e) {
            System.out.println("Error creating file: " + e.getMessage());
        }
    }

    public void initializeWaterButton(Button waterButton, LocalDate date) {
        // Use the preloaded emptyImage
        ImageView waterImageView = new ImageView(emptyImage);
        waterImageView.setFitWidth(40);
        waterImageView.setFitHeight(41);
        waterButton.setGraphic(waterImageView);

        // Add click event to toggle the image
        waterButton.setOnAction(event -> toggleWaterButton(waterImageView, date));
    }

    public void toggleWaterButton(ImageView waterImageView, LocalDate date) {
        // Initialize water intake for the date if not already present
        waterIntakeByDate.putIfAbsent(date, 0);

        // Toggle the image and update the water intake count
        if (waterImageView.getImage().equals(emptyImage)) {
            waterImageView.setImage(drankImage);
            waterIntakeByDate.put(date, waterIntakeByDate.get(date) + 1);
            System.out.println("Drank a cup of water. Total: " + waterIntakeByDate.get(date));
        } else {
            waterImageView.setImage(emptyImage);
            waterIntakeByDate.put(date, Math.max(0, waterIntakeByDate.get(date) - 1));
            System.out.println("Reset a cup of water. Total: " + waterIntakeByDate.get(date));
        }

        // Save water intake to file
        saveWaterIntakeToFile();
    }

    public void saveWaterIntakeToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("WaterIntake.txt"))) {
            for (Map.Entry<LocalDate, Integer> entry : waterIntakeByDate.entrySet()) {
                writer.write(entry.getKey() + "#" + entry.getValue());
                writer.newLine();
            }
            System.out.println("Water intake saved to file.");
        } catch (IOException e) {
            System.out.println("Error saving water intake: " + e.getMessage());
        }
    }
}

class Task {
    public LocalDate date;
    public String content;
    public boolean isPriority;
    public String status;

    public Task(LocalDate date, String content, boolean isPriority, String status) {
        this.date = date;
        this.content = content;
        this.isPriority = isPriority;
        this.status = status;
    }

    // Getters and setters
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public boolean isPriority() { return isPriority; }
    public void setPriority(boolean priority) { isPriority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
