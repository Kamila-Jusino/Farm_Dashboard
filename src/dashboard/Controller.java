package dashboard;

import javafx.fxml.FXML;
import javafx.scene.control.TreeView;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.scene.Scene;

public class Controller {

    @FXML
    private TreeView<?> treeView;

    @FXML
    private VBox vboxItemCommands;

    @FXML
    private VBox vboxContainerCommands;

    @FXML
    private VBox vboxNodeProperties;

    @FXML
    private VBox vboxDroneActions;

    private Scene scene;

    @FXML
    public void initialize() {
        // No ChoiceBox, no TextArea, nothing else to initialize yet.
        System.out.println("Controller initialized successfully.");
    }

    public void setScene(Scene scene) {
        this.scene = scene;
    }
}
