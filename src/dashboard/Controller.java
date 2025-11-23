// File: dashboard/Controller.java
package dashboard;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// NOTE: You must have the Item, ItemContainer, and SimpleItem classes
// defined and accessible for this controller to compile and run.

public class Controller {

    @FXML private TreeView<String> treeView;
    @FXML private TitledPane itemCommandList;
    @FXML private TitledPane containerCommandList;
    @FXML private TextArea txtNodeProperties;
    @FXML private TextArea txtNotifications1;
    @FXML private Canvas farmCanvas;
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

    private TreeItem<String> currentSelectedNode;
    private Visualization visualization;   
    private Drone activeDrone;
    private Timeline droneTimeline;
    private static final double DRONE_SPEED_UNITS_PER_SECOND = 220.0;

    @FXML
    public void initialize() {
        System.out.println("Controller initialized.");

        //  MAKE TEXT AREAS READ ONLY 
        txtNodeProperties.setEditable(false);
        txtNotifications1.setEditable(false);
        
        // NOTE: Removed DataPersistence initialization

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
        setupCommandPanes();
        visualization = new Visualization(farmCanvas);   
        redrawVisualization();                           

    }
    
    private void redrawVisualization() {
        if (visualization != null && farmRoot != null) {
            visualization.renderFarm(farmRoot, activeDrone);
        }
    }

    private void initializeDataModel() {
        // Always create a fresh empty farm root
        // User will add all items and containers manually
        // NOTE: Assuming ItemContainer constructor exists: 
        // ItemContainer(String name, double price, double x, double y, double length, double width, double height)
        // If your constructor is different, you must adjust this line.
        farmRoot = new ItemContainer("Farm", 0, 0, 0, 1000, 1000, 100); 
        notify("Created new empty farm. Add items and containers to get started!");
    }

    private void populateTreeView() {
        // Start with empty tree - only show the root "Farm"
        // User will add all items and containers manually
        TreeItem<String> root = new TreeItem<>("Farm");
        root.setExpanded(true);
        treeItemMap.put(root, farmRoot);
        
        treeView.setRoot(root);
    }
    
    // Helper method to rebuild tree when items are added (for future use if needed)
    private void buildTreeFromContainer(TreeItem<String> parentNode, ItemContainer container) {
        for (Item item : container.getItems()) {
            TreeItem<String> itemNode = new TreeItem<>(item.getName());
            treeItemMap.put(itemNode, item);
            parentNode.getChildren().add(itemNode);
            
            // If it's a container, recursively build its children
            if (item instanceof ItemContainer) {
                buildTreeFromContainer(itemNode, (ItemContainer) item);
            }
        }
    }

    private void setupCommandPanes() {
        // Always show both command lists
        itemCommands.setItems(FXCollections.observableArrayList(
                "Rename",
                "Change Location",
                "Change price",
                "Change dimensions",
                "Delete"
        ));
        
        containerCommands.setItems(FXCollections.observableArrayList(
                "Rename",
                "Change Location",
                "Change price",
                "Change dimensions",
                "Add item",
                "Add item-container",
                "Delete"
        ));
        
        // Expand both panes by default
        itemCommandList.setExpanded(true);
        containerCommandList.setExpanded(true);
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
        txtNodeProperties.clear();

        if (value == null) return;

        Item item = treeItemMap.get(node);

        if (item != null) {
            displayItemProperties(item);
        } else {
            txtNodeProperties.setText("Type: " + node.getValue() + "\n" +
                    "Path: " + buildNodePath(node) + "\n" +
                    "Children: " + node.getChildren().size());
        }
    }

    private void displayItemProperties(Item item) {
        StringBuilder properties = new StringBuilder();
        
        if (item instanceof ItemContainer) {
            properties.append("Type: Container\n");
        } else {
            properties.append("Type: Item\n");
        }
        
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
        // Error handling: Check if node is selected
        if (node == null) {
            showError("No Selection", "Please select an item or container from the tree view first.");
            return;
        }
        
        Item item = treeItemMap.get(node);
        
        // Error handling: Check if item exists (should always exist except for root)
        if (item == null) {
            showError("Invalid Selection", "Please select an item or container first.");
            return;
        }
        
        // Error handling: Item commands on containers should show error popup
        if (item instanceof ItemContainer) {
            showError("Wrong Command Pane", 
                     "You are trying to use an Item Command on a Container.\n\n" +
                     "Command: '" + command + "'\n" +
                     "Selected: '" + item.getName() + "' (Container)\n\n" +
                     "Please use the 'Container Commands' pane below instead.");
            return;
        }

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
                handleDelete(node, item);
                break;
        }
    }

    private void handleContainerCommand(String command, TreeItem<String> node) {
        // Error handling: Check if node is selected
        if (node == null) {
            showError("No Selection", "Please select a container from the tree view first.");
            return;
        }
        
        Item item = treeItemMap.get(node);
        
        // Error handling: Check if item exists
        if (item == null) {
            showError("Invalid Selection", "Please select a container first.");
            return;
        }
        
        // Error handling: Container commands on simple items should show error popup
        if (!(item instanceof ItemContainer)) {
            showError("Wrong Command Pane", 
                     "You are trying to use a Container Command on a simple Item.\n\n" +
                     "Command: '" + command + "'\n" +
                     "Selected: '" + item.getName() + "' (Item)\n\n" +
                     "Please use the 'Item Commands' pane above instead.");
            return;
        }
        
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
                handleDelete(node, container);
                break;
        }
    }
    

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        notify("Error: " + title);
    }

    private void handleRename(Item item, TreeItem<String> node) {
        TextInputDialog dialog = new TextInputDialog(item.getName());
        dialog.setTitle("Rename");
        dialog.setHeaderText("Rename " + item.getName());
        dialog.setContentText("Enter new name:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            if (name.trim().isEmpty()) {
                showError("Invalid Name", "Name cannot be empty.");
                return;
            }
            String oldName = item.getName();
            item.setName(name);
            node.setValue(name);
            notify("Renamed '" + oldName + "' to '" + name + "'");
            updateUIBasedOnSelection(node);
            redrawVisualization();
            // NOTE: Removed saveData() call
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
                redrawVisualization();
                // NOTE: Removed saveData() call
            } catch (NumberFormatException e) {
                showError("Invalid Input", "Please enter valid numbers for coordinates.");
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
                if (price < 0) {
                    showError("Invalid Price", "Price cannot be negative.");
                    return;
                }
                item.setPrice(price);
                notify("Changed price of '" + item.getName() + "' to $" + price);
                updateUIBasedOnSelection(currentSelectedNode);
                // NOTE: Removed saveData() call
            } catch (NumberFormatException e) {
                showError("Invalid Input", "Please enter a valid number for price.");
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
                
                if (length <= 0 || width <= 0 || height <= 0) {
                    showError("Invalid Dimensions", "Dimensions must be greater than 0.");
                    return;
                }
                
                item.setLength(length);
                item.setWidth(width);
                item.setHeight(height);
                
                notify("Changed dimensions of '" + item.getName() + "' to " + 
                       length + "x" + width + "x" + height);
                updateUIBasedOnSelection(currentSelectedNode);
                redrawVisualization();
                // NOTE: Removed saveData() call
            } catch (NumberFormatException e) {
                showError("Invalid Input", "Please enter valid numbers for dimensions.");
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
                String name = nameField.getText().trim();
                if (name.isEmpty()) {
                    showError("Invalid Name", "Name cannot be empty.");
                    return;
                }
                
                double price = Double.parseDouble(priceField.getText());
                double x = Double.parseDouble(xField.getText());
                double y = Double.parseDouble(yField.getText());
                double length = Double.parseDouble(lengthField.getText());
                double width = Double.parseDouble(widthField.getText());
                double height = Double.parseDouble(heightField.getText());

                if (price < 0 || length <= 0 || width <= 0 || height <= 0) {
                    showError("Invalid Values", "Price cannot be negative and dimensions must be greater than 0.");
                    return;
                }
                if (x < 0 || y < 0 || x + width > container.getWidth() || y + length > container.getLength()) {
                	showError("Invalid Placement", "Item does not fit inside container '" + container.getName() + "'.\n" + "Items must stay completely within the container's boundaries.");
                    return;
                }
                // NOTE: Assuming SimpleItem constructor exists:
                // SimpleItem(String name, double price, double x, double y, double length, double width, double height)
                Item newItem;
                if ("drone".equalsIgnoreCase(name)) {
                    Drone drone = new Drone(name, price, x, y, length, width, height);
                    newItem = drone;
                    registerDrone(drone, container);
                } else {
                    newItem = new SimpleItem(name, price, x, y, length, width, height);
                }
                container.addItem(newItem);

                TreeItem<String> newNode = new TreeItem<>(name);
                treeItemMap.put(newNode, newItem);
                containerNode.getChildren().add(newNode);
                containerNode.setExpanded(true);
                
                notify("Added item '" + name + "' to " + container.getName());
                updateUIBasedOnSelection(containerNode);
                redrawVisualization();
                // NOTE: Removed saveData() call
            } catch (NumberFormatException e) {
                showError("Invalid Input", "Please enter valid numbers for all numeric fields.");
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
                String name = nameField.getText().trim();
                if (name.isEmpty()) {
                    showError("Invalid Name", "Name cannot be empty.");
                    return;
                }
                
                double price = Double.parseDouble(priceField.getText());
                double x = Double.parseDouble(xField.getText());
                double y = Double.parseDouble(yField.getText());
                double length = Double.parseDouble(lengthField.getText());
                double width = Double.parseDouble(widthField.getText());
                double height = Double.parseDouble(heightField.getText());

                if (price < 0 || length <= 0 || width <= 0 || height <= 0) {
                    showError("Invalid Values", "Price cannot be negative and dimensions must be greater than 0.");
                    return;
                }

                ItemContainer newContainer = new ItemContainer(name, price, x, y, length, width, height);
                parentContainer.addItemContainer(newContainer);

                TreeItem<String> newNode = new TreeItem<>(name);
                treeItemMap.put(newNode, newContainer);
                parentNode.getChildren().add(newNode);
                parentNode.setExpanded(true);
                
                notify("Added container '" + name + "' to " + parentContainer.getName());
                updateUIBasedOnSelection(parentNode);
                redrawVisualization();
                // NOTE: Removed saveData() call
            } catch (NumberFormatException e) {
                showError("Invalid Input", "Please enter valid numbers for all numeric fields.");
            }
        }
    }

    private void handleDelete(TreeItem<String> node, Item item) {
        // Can't delete the root farm
        if (node == treeView.getRoot()) {
            showError("Cannot Delete", "You cannot delete the Farm root.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Confirmation");
        alert.setHeaderText("Delete " + item.getName() + "?");
        
        String warningMsg = "This action cannot be undone.";
        if (item instanceof ItemContainer) {
            ItemContainer container = (ItemContainer) item;
            if (!container.getItems().isEmpty()) {
                warningMsg += "\nThis container has " + container.getItems().size() + 
                             " item(s) inside. They will also be deleted.";
            }
        }
        alert.setContentText(warningMsg);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            TreeItem<String> parent = node.getParent();
            if (parent != null) {
                parent.getChildren().remove(node);
                
                // Remove from actual data structure
                Item parentItem = treeItemMap.get(parent);
                if (parentItem instanceof ItemContainer) {
                    ((ItemContainer) parentItem).removeComponent(item);
                }
                
                treeItemMap.remove(node);
                notify("Deleted '" + item.getName() + "'");

                if (item == activeDrone) {
                    stopDroneAnimation();
                    activeDrone = null;
                    notify("Drone removed from the farm.");
                }
                
                // Clear selections
                txtNodeProperties.clear();
                redrawVisualization();
                // NOTE: Removed saveData() call
            }
        }
    }

    private void setupRadioButtons() {
        rbVisitItem.setOnAction(e -> handleVisitRadio());
        rbScanFarm.setOnAction(e -> handleScanRadio());
        rbCheckPest.setOnAction(e -> handleScanRadio());
        rbCropYeild.setOnAction(e -> handleCropYeild());
        rbLifestock.setOnAction(e -> handleLiveStock());
        rbWaterLevels.setOnAction(e -> handleWater());
        rbCheckFence.setOnAction(e -> handleScanRadio());
        rbGenerateMap.setOnAction(e -> notify("Map generated"));
        rbTrackInventory.setOnAction(e -> notify("Inventory Updated"));
        rbCheckTemp.setOnAction(e -> notify("Temperature status OK"));
    }
    
    private void handleWater() {
        // First, check if a drone is available
        if (!ensureDroneAvailable("visit water containers")) {
            resetDroneCommandToggle();
            return;
        }

        // 1. Find all "crop" items
        List<Item> cropItems = new ArrayList<>();
        // Start the recursive search from the main farmRoot
        findItemsByName("water", farmRoot, cropItems); 

        // 2. Check if any crops were found
        if (cropItems.isEmpty()) {
            notify("No items named 'water' found on the farm.");
            resetDroneCommandToggle();
            return;
        }

        // 3. initiate path variable
        List<Point2D> path = new ArrayList<>();
        path.add(getDroneCenter()); // Start from the drone's current position

        // 4. iterate through crop items and add their centers to the path
        for (Item crop : cropItems) {
            path.add(getItemCenter(crop));
        }

        // 5. (Optional) Add a path back to the starting point
        path.add(getDroneCenter());

        // 6. Run the animation
        runDroneAnimation(path, () -> notify("Drone water scan completed for " + cropItems.size() + " items."));

        notify("Dispatching drone to scan " + cropItems.size() + " water...");
        resetDroneCommandToggle(); // Reset the radio button so it can be clicked again
    }
    private void handleLiveStock() {
        // First, check if a drone is available
        if (!ensureDroneAvailable("visit animals")) {
            resetDroneCommandToggle();
            return;
        }

        // 1. Find all "crop" items
        List<Item> cropItems = new ArrayList<>();
        // Start the recursive search from the main farmRoot
        findItemsByName("livestock", farmRoot, cropItems); 

        // 2. Check if any crops were found
        if (cropItems.isEmpty()) {
            notify("No items named 'livestock' found on the farm.");
            resetDroneCommandToggle();
            return;
        }

        // 3. initiate path variable
        List<Point2D> path = new ArrayList<>();
        path.add(getDroneCenter()); // Start from the drone's current position

        // 4. iterate through crop items and add their centers to the path
        for (Item crop : cropItems) {
            path.add(getItemCenter(crop));
        }

        // 5. (Optional) Add a path back to the starting point
        path.add(getDroneCenter());

        // 6. Run the animation
        runDroneAnimation(path, () -> notify("Drone livestock scan completed for " + cropItems.size() + " items."));

        notify("Dispatching drone to scan " + cropItems.size() + " animal(s)...");
        resetDroneCommandToggle(); // Reset the radio button so it can be clicked again
    }
    
    private void handleCropYeild() {
        // First, check if a drone is available
        if (!ensureDroneAvailable("visit crops")) {
            resetDroneCommandToggle();
            return;
        }

        // 1. Find all "crop" items
        List<Item> cropItems = new ArrayList<>();
        // Start the recursive search from the main farmRoot
        findItemsByName("crop", farmRoot, cropItems); 

        // 2. Check if any crops were found
        if (cropItems.isEmpty()) {
            notify("No items named 'crop' found on the farm.");
            resetDroneCommandToggle();
            return;
        }

        // 3. initiate path variable
        List<Point2D> path = new ArrayList<>();
        path.add(getDroneCenter()); // Start from the drone's current position

        // 4. iterate through crop items and add their centers to the path
        for (Item crop : cropItems) {
            path.add(getItemCenter(crop));
        }

        // 5. (Optional) Add a path back to the starting point
        path.add(getDroneCenter());

        // 6. Run the animation
        runDroneAnimation(path, () -> notify("Drone crop yield scan completed for " + cropItems.size() + " items."));

        notify("Dispatching drone to scan " + cropItems.size() + " crop(s)...");
        resetDroneCommandToggle(); // Reset the radio button so it can be clicked again
}
    

    private void handleVisitRadio() {
        TreeItem<String> selectedNode = treeView.getSelectionModel().getSelectedItem();
        if (selectedNode == null) {
            showError("No Selection", "Select an item or container in the tree first.");
            resetDroneCommandToggle();
            return;
        }
        Item target = treeItemMap.get(selectedNode);
        if (target == null) {
            showError("Invalid Target", "Select a valid item or container to visit.");
            resetDroneCommandToggle();
            return;
        }
        currentSelectedNode = selectedNode;
        animateDroneVisit(target);
        resetDroneCommandToggle();
    }

    private void handleScanRadio() {
        animateFarmScan();
        resetDroneCommandToggle();
    }

    private void notifyUnimplemented(RadioButton button) {
        notify("Command '" + button.getText() + "' is not implemented yet.");
        resetDroneCommandToggle();
    }

    private void resetDroneCommandToggle() {
        droneActionGroup.selectToggle(null);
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
    
    /**
     * Recursively finds all items (including simple items and containers) matching
     * the given name, starting from the specified container.
     *
     * @param nameToFind The name of the item to find (case-insensitive).
     * @param container  The container to start the search from (e.g., farmRoot).
     * @param results    A list to which all found items will be added.
     */
    private void findItemsByName(String nameToFind, ItemContainer container, List<Item> results) {
        if (container == null || container.getItems() == null) {
            return;
        }

        // Iterate through all items in the current container
        for (Item item : container.getItems()) {
            
            // Check if the current item's name matches
            if (item.getName().equalsIgnoreCase(nameToFind)) {
                results.add(item);
            }

            // If the item is also a container, search inside it recursively
            if (item instanceof ItemContainer) {
                findItemsByName(nameToFind, (ItemContainer) item, results);
            }
        }
    }
    
    /**
     * Save all farm data to file (Method is now a NO-OP, as DataPersistence was removed)
     */
    // NOTE: Removed private void saveData() method entirely.

    public void setScene(Scene scene) {
        // Scene setter for future use
    }

    private void registerDrone(Drone drone, ItemContainer parentContainer) {
        if (parentContainer != null) {
            positionDroneInsideContainer(drone, parentContainer);
        }
        activeDrone = drone;
        notify("Drone '" + drone.getName() + "' is ready for missions.");
        redrawVisualization();
    }

    private void positionDroneInsideContainer(Drone drone, ItemContainer container) {
        double centeredX = container.getLocationX() + Math.max(0, (container.getWidth() - drone.getWidth()) / 2.0);
        double centeredY = container.getLocationY() + Math.max(0, (container.getLength() - drone.getLength()) / 2.0);
        drone.setLocationX(centeredX);
        drone.setLocationY(centeredY);
    }

    private boolean ensureDroneAvailable(String action) {
        if (activeDrone == null) {
            showError("Drone Required", "Add a 'Drone' item (inside the Command Center) before trying to " + action + ".");
            return false;
        }
        return true;
    }

    private Point2D getItemCenter(Item item) {
        double centerX = item.getLocationX() + (item.getWidth() / 2.0);
        double centerY = item.getLocationY() + (item.getLength() / 2.0);
        return new Point2D(centerX, centerY);
    }

    private void updateDroneCenter(Point2D center) {
        if (activeDrone == null) {
            return;
        }
        activeDrone.setLocationX(center.getX() - (activeDrone.getWidth() / 2.0));
        activeDrone.setLocationY(center.getY() - (activeDrone.getLength() / 2.0));
    }

    private Point2D getDroneCenter() {
        if (activeDrone == null) {
            return Point2D.ZERO;
        }
        return getItemCenter(activeDrone);
    }

    private void animateDroneVisit(Item target) {
        if (!ensureDroneAvailable("visit an item or container")) {
            return;
        }
        if (target == activeDrone) {
            notify("Drone is already selected.");
            return;
        }

        List<Point2D> path = new ArrayList<>();
        path.add(getDroneCenter());
        path.add(getItemCenter(target));
        runDroneAnimation(path, () -> notify("Drone reached '" + target.getName() + "'."));
    }

    private void animateFarmScan() {
        if (!ensureDroneAvailable("scan the farm")) {
            return;
        }

        double maxX = farmRoot.getWidth();
        double maxY = farmRoot.getLength();

        List<Point2D> path = new ArrayList<>();
        Point2D start = getDroneCenter();
        path.add(start);
        path.add(new Point2D(0, 0));
        path.add(new Point2D(maxX, 0));
        path.add(new Point2D(maxX, maxY));
        path.add(new Point2D(0, maxY));
        path.add(start);

        runDroneAnimation(path, () -> notify("Drone scan completed."));
    }

    private void runDroneAnimation(List<Point2D> waypoints, Runnable onFinish) {
        if (waypoints == null || waypoints.size() < 2) {
            return;
        }

        stopDroneAnimation();

        final double stepMillis = 16;
        final double distancePerFrame = DRONE_SPEED_UNITS_PER_SECOND * (stepMillis / 1000.0);
        final int[] segmentIndex = {0};
        final double[] distanceAlongSegment = {0};

        droneTimeline = new Timeline(new KeyFrame(Duration.millis(stepMillis), event -> {
            int current = segmentIndex[0];
            if (current >= waypoints.size() - 1) {
                stopDroneAnimation();
                if (onFinish != null) {
                    onFinish.run();
                }
                return;
            }

            Point2D from = waypoints.get(current);
            Point2D to = waypoints.get(current + 1);
            double segmentLength = from.distance(to);
            if (segmentLength == 0) {
                segmentIndex[0]++;
                distanceAlongSegment[0] = 0;
                return;
            }

            distanceAlongSegment[0] += distancePerFrame;
            double progress = distanceAlongSegment[0] / segmentLength;

            if (progress >= 1.0) {
                updateDroneCenter(to);
                redrawVisualization();
                segmentIndex[0]++;
                distanceAlongSegment[0] = 0;
                if (segmentIndex[0] >= waypoints.size() - 1) {
                    stopDroneAnimation();
                    if (onFinish != null) {
                        onFinish.run();
                    }
                }
                return;
            }

            double newX = from.getX() + (to.getX() - from.getX()) * progress;
            double newY = from.getY() + (to.getY() - from.getY()) * progress;
            updateDroneCenter(new Point2D(newX, newY));
            redrawVisualization();
        }));

        droneTimeline.setCycleCount(Timeline.INDEFINITE);
        droneTimeline.play();
    }

    private void stopDroneAnimation() {
        if (droneTimeline != null) {
            droneTimeline.stop();
            droneTimeline = null;
        }
    }
}