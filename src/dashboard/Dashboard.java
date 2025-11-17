package dashboard;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Farm Dashboard - JavaFX Application
 * 
 * The Dashboard class serves as the main entry point for the Farm Dashboard project.
 * It launches the main window and follows the Singleton design pattern to ensure
 * that only one instance of the dashboard exists throughout the application's lifecycle.
 * 
 * The Farm Dashboard allows users to manage farm items and item containers,
 * providing an organized view of resources such as equipment, livestock, and buildings.
 */
public class Dashboard extends Application {

    // Singleton instance
    private static Dashboard instance;

    private Stage primaryStage;

    /**
     * Default constructor.
     * Enforces the Singleton pattern by preventing multiple Dashboard instances.
     */
    public Dashboard() {
        if (instance != null) {
            throw new IllegalStateException("Dashboard already initialized!");
        }
        instance = this;
    }

    /**
     * Provides global access to the Dashboard instance.
     * 
     * @return the single Dashboard instance
     */
    public static Dashboard getInstance() {
        return instance;
    }

    @Override
    public void start(Stage stage) throws Exception {
        this.primaryStage = stage;

        FXMLLoader loader = new FXMLLoader(getClass().getResource("DashBoard.fxml"));

        Parent root = loader.load();

        Scene scene = new Scene(root, 1200, 800); // a little larger for the full dashboard

        Controller controller = loader.getController();
        controller.setScene(scene);

        stage.setScene(scene);
        stage.setTitle("Farm Dashboard");
        stage.show();
    }

    /**
     * Returns the main stage (window) of the application.
     * This is useful for switching views or displaying popups.
     * 
     * @return primary Stage object
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Application entry point.
     * 
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}











//https://www.youtube.com/watch?v=0wQ68q7PD9w&t=513s
// https://jenkov.com/tutorials/javafx/fxml.html
//https://dev.java/learn/javafx/fxml/