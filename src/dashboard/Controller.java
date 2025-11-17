package dashboard;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.Scene;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class Controller {

    @FXML private TreeView<String> treeView;
    @FXML private TitledPane itemCommandList;
    @FXML private TitledPane containerCommandList;
    @FXML private TextArea txtNodeProperties;
    @FXML private TextArea txtNotifications1;
    
    @FXML private RadioButton rbVisitItem;
    @FXML private RadioButton rbScanFarm;
    @FXML private RadioButton rbCheckPest;
    @FXML private RadioButton rbCropYeild;
    @FXML private RadioButton rbLifestock;
    @FXML private RadioButton rbWaterLevels;
    @FXML private RadioButton rbCheckFence;
    @FXML private RadioButton rbGenerateMap;
    @FXML private RadioButton rbTrackInventory;
    @FXML private RadioButton rbCheckTemp;

    private ListView<String> itemCommands;
    private ListView<String> containerCommands;
    private ToggleGroup droneActionGroup;
    
    // Map to link TreeItems to actual Item/ItemContainer objects
    private Map<TreeItem<String>, Item> treeItemMap = new HashMap<>();
    
    // Root container representing the farm
    private ItemContainer farmRoot;
    
    private Scene scene;
    private TreeItem<String> currentSelectedNode;

    @FXML
    public void initialize() {
        System.out.println("Controller initialized.");

        // Retrieve ListViews inside TitledPanes
        itemCommands = (ListView<String>) itemCommandList.getContent();
        containerCommands = (ListView<String>) containerCommandList.getContent();

        // Create single toggle group for all drone radio buttons
        droneActionGroup = new ToggleGroup();
        rbVisitItem.setToggleGroup(droneActionGroup);
        rbScanFarm.setToggleGroup(droneActionGroup);
        rbCheckPest.setToggleGroup(droneActionGroup);
        rbCropYeild.setToggleGroup(droneActionGroup);
        rbLifestock.setToggleGroup(droneActionGroup);
        rbWaterLevels.setToggleGroup(droneActionGroup);
        rbCheckFence.setToggleGroup(droneActionGroup);
        rbGenerateMap.setToggleGroup(droneActionGroup);
        rbTrackInventory.setToggleGroup(droneActionGroup);
        rbCheckTemp.setToggleGroup(droneActionGroup);

        initializeDataModel();
        populateTreeView();
        setupTreeSelectionListener();
        setupRadioButtons();
        setupCommandListeners();
    }

    private void initializeDataModel() {
        // Create root farm container
        farmRoot = new ItemContainer("Farm", 0, 0, 0, 1000, 1000, 100);
    }

    private void populateTreeView() {
        TreeItem<String> root = new TreeItem<>("Farm");
        root.setExpanded(true);
        treeItemMap.put(root, farmRoot);

        // Items section
        TreeItem<String> itemsCategory = new TreeItem<>("Items");
        itemsCategory.setExpanded(true);
        
        // Create individual items
        TreeItem<String> waterTankNode = new TreeItem<>("Water Tank");
        TreeItem<String> feedContainerNode = new TreeItem<>("Feed Container");
        
        // Create actual objects and map them
        SimpleItem waterTank = new SimpleItem("Water Tank", 500.0, 10, 20, 5, 5, 10);
        SimpleItem feedContainer = new SimpleItem("Feed Container", 300.0, 30, 40, 4, 4, 8);
        
        treeItemMap.put(waterTankNode, waterTank);
        treeItemMap.put(feedContainerNode, feedContainer);
        
        itemsCategory.getChildren().addAll(waterTankNode, feedContainerNode);

        // Containers section
        TreeItem<String> containersCategory = new TreeItem<>("Item Containers");
        containersCategory.setExpanded(true);
        
        TreeItem<String> barnNode = new TreeItem<>("Barn");
        TreeItem<String> shedNode = new TreeItem<>("Shed");
        TreeItem<String> droneBayNode = new TreeItem<>("Drone Bay");
        
        ItemContainer barn = new ItemContainer("Barn", 5000.0, 100, 100, 50, 40, 20);
        ItemContainer shed = new ItemContainer("Shed", 2000.0, 200, 150, 30, 20, 15);
        ItemContainer droneBay = new ItemContainer("Drone Bay", 1000.0, 50, 60, 6, 6, 3);
        
        treeItemMap.put(barnNode, barn);
        treeItemMap.put(shedNode, shed);
        treeItemMap.put(droneBayNode, droneBay);
        
        containersCategory.getChildren().addAll(barnNode, shedNode, droneBayNode);

        root.getChildren().addAll(itemsCategory, containersCategory);
        treeView.setRoot(root);
    }

    private void setupTreeSelectionListener() {
        treeView.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV == null) return;

            currentSelectedNode = newV;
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
        txtNodeProperties.clear();
        
        // Collapse all TitledPanes first
        itemCommandList.setExpanded(false);
        containerCommandList.setExpanded(false);

        if (value == null) return;

        Item item = treeItemMap.get(node);

        // ITEM COMMANDS
        if (isItem(node) && item != null) {
            itemCommands.setItems(FXCollections.observableArrayList(
                    "Rename",
                    "Change Location",
                    "Change price",
                    "Change dimensions",
                    "Delete"
            ));
            notify("Loaded Item commands for: " + value);
            
            // Display item properties
            displayItemProperties(item);
            
            // Auto-expand Item Command pane
            itemCommandList.setExpanded(true);
        }

        // CONTAINER COMMANDS
        else if (isContainer(node) && item instanceof ItemContainer) {
            containerCommands.setItems(FXCollections.observableArrayList(
                    "Rename",
                    "Change Location",
                    "Change price",
                    "Change dimensions",
                    "Add item",
                    "Add item-container",
                    "Delete"
            ));
            notify("Loaded Container commands for: " + value);
            
            // Display container properties
            displayItemProperties(item);
            
            // Auto-expand Container Command pane
            containerCommandList.setExpanded(true);
        }

        // NODE PROPERTIES (for categories or other nodes)
        else {
            txtNodeProperties.setText(
                    "Type: " + node.getValue() + "\n" +
                    "Path: " + buildNodePath(node) + "\n" +
                    "Children: " + node.getChildren().size()
            );
        }
    }

    private void displayItemProperties(Item item) {
        StringBuilder properties = new StringBuilder();
        
        properties.append("Name: ").append(item.getName()).append("\n");
        properties.append("Price: $").append(String.format("%.2f", item.getPrice())).append("\n");
        properties.append("Location: (").append(item.getLocationX()).append(", ").append(item.getLocationY()).append(")\n");
        properties.append("Dimensions: ").append(item.getLength()).append(" x ").append(item.getWidth()).append(" x ").append(item.getHeight()).append("\n");
        
        if (item instanceof ItemContainer) {
            ItemContainer container = (ItemContainer) item;
            properties.append("Contains: ").append(container.getItems().size()).append(" items\n");
        }
        
        txtNodeProperties.setText(properties.toString());
    }

    private void setupCommandListeners() {
        // Item commands listener
        itemCommands.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                String command = itemCommands.getSelectionModel().getSelectedItem();
                if (command != null && currentSelectedNode != null) {
                    handleItemCommand(command, currentSelectedNode);
                }
            }
        });

        // Container commands listener
        containerCommands.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                String command = containerCommands.getSelectionModel().getSelectedItem();
                if (command != null && currentSelectedNode != null) {
                    handleContainerCommand(command, currentSelectedNode);
                }
            }
        });
    }

    private void handleItemCommand(String command, TreeItem<String> node) {
        Item item = treeItemMap.get(node);
        if (item == null) return;

        switch (command) {
            case "Rename":
                handleRename(item, node);
                break;
            case "Change Location":
                handleChangeLocation(item);
                break;
            case "Change price":
                handleChangePrice(item);
                break;
            case "Change dimensions":
                handleChangeDimensions(item);
                break;
            case "Delete":
                handleDelete(node);
                break;
        }
    }

    private void handleContainerCommand(String command, TreeItem<String> node) {
        Item item = treeItemMap.get(node);
        if (!(item instanceof ItemContainer)) return;
        
        ItemContainer container = (ItemContainer) item;

        switch (command) {
            case "Rename":
                handleRename(container, node);
                break;
            case "Change Location":
                handleChangeLocation(container);
                break;
            case "Change price":
                handleChangePrice(container);
                break;
            case "Change dimensions":
                handleChangeDimensions(container);
                break;
            case "Add item":
                handleAddItem(container, node);
                break;
            case "Add item-container":
                handleAddItemContainer(container, node);
                break;
            case "Delete":
                handleDelete(node);
                break;
        }
    }

    private void handleRename(Item item, TreeItem<String> node) {
        TextInputDialog dialog = new TextInputDialog(item.getName());
        dialog.setTitle("Rename");
        dialog.setHeaderText("Rename " + item.getName());
        dialog.setContentText("Enter new name:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            String oldName = item.getName();
            item.setName(name);
            node.setValue(name);
            notify("Renamed '" + oldName + "' to '" + name + "'");
            updateUIBasedOnSelection(node);
        });
    }

    private void handleChangeLocation(Item item) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Change Location");
        dialog.setHeaderText("Change location for " + item.getName());

        TextField xField = new TextField(String.valueOf(item.getLocationX()));
        TextField yField = new TextField(String.valueOf(item.getLocationY()));

        VBox content = new VBox(10);
        content.setPadding(new Insets(10));
        content.getChildren().addAll(
                new Label("X coordinate:"), xField,
                new Label("Y coordinate:"), yField
        );

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                double x = Double.parseDouble(xField.getText());
                double y = Double.parseDouble(yField.getText());
                item.setLocationX(x);
                item.setLocationY(y);
                notify("Changed location of '" + item.getName() + "' to (" + x + ", " + y + ")");
                updateUIBasedOnSelection(currentSelectedNode);
            } catch (NumberFormatException e) {
                notify("Invalid number format for location");
            }
        }
    }

    private void handleChangePrice(Item item) {
        TextInputDialog dialog = new TextInputDialog(String.valueOf(item.getPrice()));
        dialog.setTitle("Change Price");
        dialog.setHeaderText("Change price for " + item.getName());
        dialog.setContentText("Enter new price:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(priceStr -> {
            try {
                double price = Double.parseDouble(priceStr);
                item.setPrice(price);
                notify("Changed price of '" + item.getName() + "' to $" + price);
                updateUIBasedOnSelection(currentSelectedNode);
            } catch (NumberFormatException e) {
                notify("Invalid price format");
            }
        });
    }

    private void handleChangeDimensions(Item item) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Change Dimensions");
        dialog.setHeaderText("Change dimensions for " + item.getName());

        TextField lengthField = new TextField(String.valueOf(item.getLength()));
        TextField widthField = new TextField(String.valueOf(item.getWidth()));
        TextField heightField = new TextField(String.valueOf(item.getHeight()));

        VBox content = new VBox(10);
        content.setPadding(new Insets(10));
        content.getChildren().addAll(
                new Label("Length:"), lengthField,
                new Label("Width:"), widthField,
                new Label("Height:"), heightField
        );

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                double length = Double.parseDouble(lengthField.getText());
                double width = Double.parseDouble(widthField.getText());
                double height = Double.parseDouble(heightField.getText());
                
                item.setLength(length);
                item.setWidth(width);
                item.setHeight(height);
                
                notify("Changed dimensions of '" + item.getName() + "' to " + 
                       length + "x" + width + "x" + height);
                updateUIBasedOnSelection(currentSelectedNode);
            } catch (NumberFormatException e) {
                notify("Invalid number format for dimensions");
            }
        }
    }

    private void handleAddItem(ItemContainer container, TreeItem<String> containerNode) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add Item");
        dialog.setHeaderText("Add new item to " + container.getName());

        TextField nameField = new TextField();
        TextField priceField = new TextField("0.0");
        TextField xField = new TextField("0.0");
        TextField yField = new TextField("0.0");
        TextField lengthField = new TextField("1.0");
        TextField widthField = new TextField("1.0");
        TextField heightField = new TextField("1.0");

        VBox content = new VBox(10);
        content.setPadding(new Insets(10));
        content.getChildren().addAll(
                new Label("Name:"), nameField,
                new Label("Price:"), priceField,
                new Label("X:"), xField,
                new Label("Y:"), yField,
                new Label("Length:"), lengthField,
                new Label("Width:"), widthField,
                new Label("Height:"), heightField
        );

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                String name = nameField.getText();
                double price = Double.parseDouble(priceField.getText());
                double x = Double.parseDouble(xField.getText());
                double y = Double.parseDouble(yField.getText());
                double length = Double.parseDouble(lengthField.getText());
                double width = Double.parseDouble(widthField.getText());
                double height = Double.parseDouble(heightField.getText());

                SimpleItem newItem = new SimpleItem(name, price, x, y, length, width, height);
                container.addItem(newItem);

                TreeItem<String> newNode = new TreeItem<>(name);
                treeItemMap.put(newNode, newItem);
                containerNode.getChildren().add(newNode);
                
                notify("Added item '" + name + "' to " + container.getName());
                updateUIBasedOnSelection(containerNode);
            } catch (NumberFormatException e) {
                notify("Invalid number format");
            }
        }
    }

    private void handleAddItemContainer(ItemContainer parentContainer, TreeItem<String> parentNode) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add Item Container");
        dialog.setHeaderText("Add new container to " + parentContainer.getName());

        TextField nameField = new TextField();
        TextField priceField = new TextField("0.0");
        TextField xField = new TextField("0.0");
        TextField yField = new TextField("0.0");
        TextField lengthField = new TextField("10.0");
        TextField widthField = new TextField("10.0");
        TextField heightField = new TextField("10.0");

        VBox content = new VBox(10);
        content.setPadding(new Insets(10));
        content.getChildren().addAll(
                new Label("Name:"), nameField,
                new Label("Price:"), priceField,
                new Label("X:"), xField,
                new Label("Y:"), yField,
                new Label("Length:"), lengthField,
                new Label("Width:"), widthField,
                new Label("Height:"), heightField
        );

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                String name = nameField.getText();
                double price = Double.parseDouble(priceField.getText());
                double x = Double.parseDouble(xField.getText());
                double y = Double.parseDouble(yField.getText());
                double length = Double.parseDouble(lengthField.getText());
                double width = Double.parseDouble(widthField.getText());
                double height = Double.parseDouble(heightField.getText());

                ItemContainer newContainer = new ItemContainer(name, price, x, y, length, width, height);
                parentContainer.addItemContainer(newContainer);

                TreeItem<String> newNode = new TreeItem<>(name);
                treeItemMap.put(newNode, newContainer);
                parentNode.getChildren().add(newNode);
                
                notify("Added container '" + name + "' to " + parentContainer.getName());
                updateUIBasedOnSelection(parentNode);
            } catch (NumberFormatException e) {
                notify("Invalid number format");
            }
        }
    }

    private void handleDelete(TreeItem<String> node) {
        Item item = treeItemMap.get(node);
        if (item == null) return;

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Confirmation");
        alert.setHeaderText("Delete " + item.getName() + "?");
        alert.setContentText("This action cannot be undone.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            TreeItem<String> parent = node.getParent();
            if (parent != null) {
                parent.getChildren().remove(node);
                treeItemMap.remove(node);
                notify("Deleted '" + item.getName() + "'");
                
                // Clear selections
                itemCommands.getItems().clear();
                containerCommands.getItems().clear();
                txtNodeProperties.clear();
            }
        }
    }

    private void setupRadioButtons() {
        rbVisitItem.setOnAction(e -> notify("Drone Action: Visit Item selected"));
        rbScanFarm.setOnAction(e -> notify("Drone Action: Scan Farm selected"));
        rbCheckPest.setOnAction(e -> notify("Drone Action: Check for Pest selected"));
        rbCropYeild.setOnAction(e -> notify("Drone Action: Check Crop Yield selected"));
        rbLifestock.setOnAction(e -> notify("Drone Action: Detect Livestock selected"));
        rbWaterLevels.setOnAction(e -> notify("Drone Action: Monitor Water Levels selected"));
        rbCheckFence.setOnAction(e -> notify("Drone Action: Check Fences selected"));
        rbGenerateMap.setOnAction(e -> notify("Drone Action: Generate Field Map selected"));
        rbTrackInventory.setOnAction(e -> notify("Drone Action: Track Inventory selected"));
        rbCheckTemp.setOnAction(e -> notify("Drone Action: Check Outside Temperature selected"));
    }

    private boolean isItem(TreeItem<String> node) {
        if (node.getParent() == null) return false;
        String parentValue = node.getParent().getValue();
        return "Items".equals(parentValue);
    }

    private boolean isContainer(TreeItem<String> node) {
        if (node.getParent() == null) return false;
        String parentValue = node.getParent().getValue();
        return "Item Containers".equals(parentValue) || 
               (treeItemMap.get(node) instanceof ItemContainer && 
                !("Farm".equals(node.getValue()) || "Items".equals(node.getValue()) || 
                  "Item Containers".equals(node.getValue())));
    }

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
        txtNotifications1.appendText(msg + "\n");
    }

    public void setScene(Scene scene) {
        this.scene = scene;
    }
}