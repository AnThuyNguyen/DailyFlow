package dailyflow;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

import java.io.*;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

public class MonthlyController implements Initializable {
    @FXML
    private Label monthLabel;

    @FXML
    private FlowPane moodTRackerFlowPane;
    @FXML
    private HBox moodName;
    @FXML
    private Button monthButton;


    @FXML
    private void switchToDaily(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/dailyflow/daily.fxml"));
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
    @FXML
    public void switchToWeekly(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/dailyflow/Weekly.fxml"));
        Parent root = loader.load();
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    public void displayMoods(Map<LocalDate, String> moodByDate) {
        moodTRackerFlowPane.getChildren().clear(); // Clear previous entries

        LocalDate today = LocalDate.now();
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);
        LocalDate lastDayOfMonth = today.withDayOfMonth(today.lengthOfMonth());

        for (LocalDate date = firstDayOfMonth; !date.isAfter(lastDayOfMonth); date = date.plusDays(1)) {
            // Create a square for the day
            Label daySquare = new Label(String.valueOf(date.getDayOfMonth()));
            daySquare.setPrefSize(50, 50); // Set square size
            daySquare.setAlignment(Pos.CENTER); // Center the text
            daySquare.setStyle("-fx-border-color: black; -fx-border-width: 1; -fx-font-size: 14;");

            // Check if the date has a mood
            String mood = moodByDate.get(date);
            if (mood != null) {
                // Set the background color based on the mood
                switch (mood) {
                    case "Happy":
                        daySquare.setStyle(daySquare.getStyle() + "-fx-background-color: rgb(53, 215, 177);");
                        break;
                    case "Neutral":
                        daySquare.setStyle(daySquare.getStyle() + "-fx-background-color: rgb(166, 208, 230);");
                        break;
                    case "Tired":
                        daySquare.setStyle(daySquare.getStyle() + "-fx-background-color: rgb(99, 147, 214);");
                        break;
                    case "Sad":
                        daySquare.setStyle(daySquare.getStyle() + "-fx-background-color: #9694FF;");
                        break;
                    case "Bored":
                        daySquare.setStyle(daySquare.getStyle() + "-fx-background-color: #A99AC8;");
                        break;
                    case "Stressed":
                        daySquare.setStyle(daySquare.getStyle() + "-fx-background-color: #FB8607;");
                        break;
                    case "Angry":
                        daySquare.setStyle(daySquare.getStyle() + "-fx-background-color: #FF5757;");
                        break;
                }
            } else {
                // Default color for days without mood data
                daySquare.setStyle(daySquare.getStyle() + "-fx-background-color: #B4E4FA;");
            }

            // Add the square to the FlowPane
            moodTRackerFlowPane.getChildren().add(daySquare);
        }
    }

    private void populateMoodName() {
        moodName.getChildren().clear(); // Clear any existing legend items

        // Define moods and their corresponding colors
        Map<String, String> moodColors = Map.of(
            "Happy", "rgb(53, 215, 177)",
            "Neutral", "rgb(166, 208, 230)",
            "Tired", "rgb(99, 147, 214)",
            "Sad", "#9694FF",
            "Bored", "#A99AC8",
            "Stressed", "#FB8607",
            "Angry", "#FF5757"
        );

        // Create an HBox for each mood
        for (Map.Entry<String, String> entry : moodColors.entrySet()) {
            String mood = entry.getKey();
            String color = entry.getValue();

            // Create a circle with the mood color
            javafx.scene.shape.Circle moodCircle = new javafx.scene.shape.Circle(10); // Radius of 10
            moodCircle.setStyle("-fx-fill: " + color + "; -fx-stroke: black; -fx-stroke-width: 1;");

            // Create a label with the mood name
            Label moodLabel = new Label(mood);
            moodLabel.setStyle("-fx-font-size: 14;");

            // Combine the circle and label into an HBox
            HBox moodItem = new HBox(10); // Spacing between circle and label
            moodItem.setAlignment(Pos.CENTER);
            moodItem.getChildren().addAll(moodCircle, moodLabel);

            // Add the mood item to the legend HBox
            moodName.getChildren().add(moodItem);

            // Add a spacer (region) between mood items
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS); // Make the spacer flexible
            moodName.getChildren().add(spacer);
        }
    }

    private Map<LocalDate, String> loadMoodDataForCurrentMonth() {
        Map<LocalDate, String> moodByDate = new HashMap<>();

        // Example: Load mood data from a file (MoodTracker.txt)
        File moodFile = new File("MoodTracker.txt");
        if (moodFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(moodFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split("#");
                    if (parts.length == 2) {
                        LocalDate date = LocalDate.parse(parts[0]);
                        String mood = parts[1];

                        // Only include moods for the current month
                        LocalDate today = LocalDate.now();
                        if (date.getMonth() == today.getMonth() && date.getYear() == today.getYear()) {
                            moodByDate.put(date, mood);
                        }
                    }
                }
            } catch (IOException e) {
                System.out.println("Error loading mood data: " + e.getMessage());
            }
        }

        return moodByDate;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Get the current month
        LocalDate today = LocalDate.now();
        String currentMonth = today.format(DateTimeFormatter.ofPattern("MMMM"));

        // Set the monthLabel to display the current month
        monthLabel.setText(currentMonth);

        // Load mood data for the current month
        Map<LocalDate, String> moodByDate = loadMoodDataForCurrentMonth();

        // Display the mood data in the FlowPane
        displayMoods(moodByDate);

        // Populate the mood legend
        populateMoodName();

        // Style the month button
        monthButton.setStyle("-fx-background-color: #FFB70B; ");
    }
}