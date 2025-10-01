package dailyflow;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;;

public class Main extends Application {

    public static void main(String[] args) {
        launch(args);
    }
    
    @Override
    public void start(Stage stage) throws Exception{
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("daily.fxml"));
        Parent root = fxmlLoader.load();
        
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("daily.css").toExternalForm());

        Controller controller = fxmlLoader.getController();
        controller.setMainWindow(stage);

        System.out.println(getClass().getResource("/dailyflow/MONTHLY.fxml"));

        stage.setResizable(false);
        stage.setTitle("DailyFlow");
        stage.setScene(scene);
        stage.show();
    }

}
