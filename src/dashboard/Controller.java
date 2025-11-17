package dashboard;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.Scene;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Controller {

    @FXML private TreeView<String> treeView;

    @FXML private TitledPane itemCommandList;
    @FXML private TitledPane containerCommandList;
    @FXML private TitledPane nodePropertyList;

    @FXML private TextArea txtNotifications;

    @FXML private RadioButton rbVisitItem;
    @FXML private RadioButton rbScanFarm;

    private ListView<String> itemCommands;
    private ListView<String> containerCommands;
    private ListView<String> nodeProperties;

    private Scene scene;

    @FXML
    public void initialize() {
        System.out.println("Controller initialized.");

        // Retrieve ListViews inside TitledPanes
        itemCommands = (ListView<String>) itemCommandList.getContent();
        containerCommands = (ListView<String>) containerCommandList.getContent();
        nodeProperties = (ListView<String>) nodePropertyList.getContent();

        populateTreeView();
        setupTreeSelectionListener();
        setupRadioButtons();
    }

    private void setupRadioButtons() {
        rbVisitItem.setOnAction(e -> notify("Drone Action: Visit Item selected"));
        rbScanFarm.setOnAction(e -> notify("Drone Action: Scan Farm selected"));
    }

    private void populateTreeView() {
        TreeItem<String> root = new TreeItem<>("Farm");
        root.setExpanded(true);

        TreeItem<String> items = new TreeItem<>("Items");
        items.getChildren().add(new TreeItem<>("Water Tank"));
        items.getChildren().add(new TreeItem<>("Feed Container"));
        items.getChildren().add(new TreeItem<>("Drone Bay"));

        TreeItem<String> containers = new TreeItem<>("Item Containers");
        containers.getChildren().add(new TreeItem<>("Barn"));
        containers.getChildren().add(new TreeItem<>("Shed"));

        root.getChildren().addAll(items, containers);
        treeView.setRoot(root);
    }

    private void setupTreeSelectionListener() {
        treeView.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV == null) return;

            String value = newV.getValue();
            notify("Selected: " + value);

            updateUIBasedOnSelection(newV);
        });
    }

    private void updateUIBasedOnSelection(TreeItem<String> node) {
        String value = node.getValue();

        // Clear all sections first
        itemCommands.getItems().clear();
        containerCommands.getItems().clear();
        nodeProperties.getItems().clear();

        if (value == null) return;

        // ITEM COMMANDS
        if (isItem(node)) {
            itemCommands.setItems(FXCollections.observableArrayList(
                    "Inspect " + value,
                    "Move " + value,
                    "Rename " + value
            ));
            notify("Loaded Item commands for: " + value);
        }

        // CONTAINER COMMANDS
        else if (isContainer(node)) {
            containerCommands.setItems(FXCollections.observableArrayList(
                    "Open " + value,
                    "Close " + value,
                    "Check Capacity"
            ));
            notify("Loaded Container commands for: " + value);
        }

        // NODE PROPERTIES (for demonstration)
        nodeProperties.setItems(FXCollections.observableArrayList(
                "Type: " + node.getValue(),
                "Path: " + buildNodePath(node),
                "Children: " + node.getChildren().size()
        ));
    }

    private boolean isItem(TreeItem<String> node) {
        return node.getParent() != null && "Items".equals(node.getParent().getValue());
    }

    private boolean isContainer(TreeItem<String> node) {
        return node.getParent() != null && "Item Containers".equals(node.getParent().getValue());
    }

    // Build tree path for node properties
    private String buildNodePath(TreeItem<String> node) {
        StringBuilder path = new StringBuilder(node.getValue());
        TreeItem<String> parent = node.getParent();

        while (parent != null) {
            path.insert(0, parent.getValue() + "/");
            parent = parent.getParent();
        }
        return path.toString();
    }

    private void notify(String msg) {
        txtNotifications.appendText(msg + "\n");
    }

    public void setScene(Scene scene) {
        this.scene = scene;
    }
}
