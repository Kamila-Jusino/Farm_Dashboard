package dashboard;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.scene.Scene;

public class Controller {
    @FXML
    private ChoiceBox<String> choiceBox;
    @FXML
    private TextArea messageTextArea;
    @FXML
    private ToggleButton toggleDarkMode;
    private Scene scene;
    @FXML
    public void initialize() {
        choiceBox.getItems().addAll("option 1", "option 2");
    }
    @FXML
    public void handleSelectButton() {
        String selected = choiceBox.getValue();
        if (selected != null) {
            messageTextArea.appendText(selected + " selected\n");
        }
    }
    @FXML
    public void handleDeleteButton() {
        String selected = choiceBox.getValue();
        if (selected != null) {
            messageTextArea.appendText(selected + " deleted\n");
        }
    }
    @FXML
    public void handleToggleDarkMode() {
        if (scene != null) {
            if (toggleDarkMode.isSelected()) {
                scene.getStylesheets().add(getClass().getResource("Project.css").toExternalForm());
            } else {
                scene.getStylesheets().clear();
            }
        }
    }
    public void setScene(Scene scene) {
        this.scene = scene;
    }
}
//Sources: /https://www.youtube.com/watch?v=0wQ68q7PD9w
