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
    private boolean dataLoadedFromFile = false; // Track if data was loaded from file

    @FXML
    public void initialize() {
        System.out.println("Controller initialized.");

        //  MAKE TEXT AREAS READ ONLY 
        txtNodeProperties.setEditable(false);
        txtNotifications1.setEditable(false);
        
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
        // Rebuild tree if data was loaded
        if (farmRoot != null && farmRoot.getItems().size() > 0) {
            rebuildTreeView();
        }
        setupTreeSelectionListener();
        setupRadioButtons();
        setupCommandListeners();
        setupCommandPanes();
        visualization = new Visualization(farmCanvas);   
        // Only show visualization immediately if data was NOT loaded from file
        if (!dataLoadedFromFile) {
            redrawVisualization();
        }

    }
    
    private void redrawVisualization() {
        if (visualization != null && farmRoot != null) {
            visualization.renderFarm(farmRoot, activeDrone);
        }
    }

    private void initializeDataModel() {
        // Try to load existing data
        DataPersistence.FarmData loadedData = DataPersistence.loadData();
        
        if (loadedData != null && loadedData.farmRoot != null) {
            farmRoot = loadedData.farmRoot;
            activeDrone = loadedData.activeDrone;
            dataLoadedFromFile = true; // Mark that data was loaded
            notify("Loaded farm data from file.");
        } else {
            dataLoadedFromFile = false; // Mark that it's a new farm
            // Create a fresh empty farm root
            // NOTE: Assuming ItemContainer constructor exists: 
            // ItemContainer(String name, double price, double x, double y, double length, double width, double height)
            farmRoot = new ItemContainer("Farm", 0, 0, 0, 1000, 1000, 100); 
            notify("Created new empty farm. Add items and containers to get started!");
        }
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
    
    /**
     * Rebuilds the entire tree view from the farm root structure.
     * Used when loading data from file.
     */
    private void rebuildTreeView() {
        TreeItem<String> root = treeView.getRoot();
        if (root == null) {
            root = new TreeItem<>("Farm");
            treeView.setRoot(root);
        }
        root.getChildren().clear();
        treeItemMap.clear();
        treeItemMap.put(root, farmRoot);
        buildTreeFromContainer(root, farmRoot);
        root.setExpanded(true);
    }
    
    /**
     * Saves the current farm data to file.
     */
    private void saveData() {
        DataPersistence.saveData(farmRoot, activeDrone);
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
            saveData();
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
                saveData();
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
                saveData();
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
                saveData();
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
                
                // Only check for overlaps at the farm root level (directly below farm)
                if (container == farmRoot) {
                    for (Item existingItem : container.getItems()) {
                        // Check for overlap with other items/containers at the farm root level
                        if (itemsOverlap(x, y, width, length, 
                                existingItem.getLocationX(), existingItem.getLocationY(), 
                                existingItem.getWidth(), existingItem.getLength())) {
                            showError("Overlapping Structures", "Cannot add item. The new item overlaps with existing structure '" + existingItem.getName() + "'.");
                            return;
                        }
                    }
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
                saveData();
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
                
                // Check if container fits within parent boundaries
                if (x < 0 || y < 0 || x + width > parentContainer.getWidth() || y + length > parentContainer.getLength()) {
                    showError("Invalid Placement", "Container does not fit inside '" + parentContainer.getName() + "'.\n" + "Containers must stay completely within the parent container's boundaries.");
                    return;
                }
                
                // Only check for overlaps at the farm root level (directly below farm)
                if (parentContainer == farmRoot) {
                    for (Item existingItem : parentContainer.getItems()) {
                        // Check for overlap with other items/containers at the farm root level
                        if (itemsOverlap(x, y, width, length, 
                                existingItem.getLocationX(), existingItem.getLocationY(), 
                                existingItem.getWidth(), existingItem.getLength())) {
                            showError("Overlapping Structures", "Cannot add container. The new container overlaps with existing structure '" + existingItem.getName() + "'.");
                            return;
                        }
                    }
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
                saveData();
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
                saveData();
            }
        }
    }

    private void setupRadioButtons() {
        rbVisitItem.setOnAction(e -> handleVisitRadio());
        rbScanFarm.setOnAction(e -> handleScanRadio());
        rbCheckPest.setOnAction(e -> handleCheckPest());
        rbCropYeild.setOnAction(e -> handleCropYeild());
        rbLifestock.setOnAction(e -> handleLiveStock());
        rbWaterLevels.setOnAction(e -> handleWater());
        rbCheckFence.setOnAction(e -> handleCheckFence());
        rbGenerateMap.setOnAction(e -> handleGenerateMap());
        rbTrackInventory.setOnAction(e -> handleTrackInventory());
        rbCheckTemp.setOnAction(e -> handleCheckTemp());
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
    
    private void handleCheckFence() {
        if (!ensureDroneAvailable("check fences")) {
            resetDroneCommandToggle();
            return;
        }

        // Find the Command Center container that contains the drone
        ItemContainer commandCenter = findCommandCenterContainer(activeDrone);
        if (commandCenter == null) {
            showError("Command Center Not Found", "Could not find Command Center. This should not happen.");
            resetDroneCommandToggle();
            return;
        }

        double maxX = farmRoot.getWidth();
        double maxY = farmRoot.getLength();

        // Get the center of the Command Center for return point
        Point2D commandCenterPoint = getItemCenter(commandCenter);

        // Create path to scan the perimeter (fences are typically at the boundaries)
        List<Point2D> path = new ArrayList<>();
        Point2D start = getDroneCenter();
        path.add(start);
        // Scan the perimeter (fence locations)
        path.add(new Point2D(0, 0));
        path.add(new Point2D(maxX, 0));
        path.add(new Point2D(maxX, maxY));
        path.add(new Point2D(0, maxY));
        path.add(commandCenterPoint); // Return to Command Center

        // Fence inspection status
        String status = "Fence inspection completed. Fence inspection complete. No issues detected.";

        runDroneAnimation(path, () -> notify(status));
        resetDroneCommandToggle();
    }
    
    private void handleCheckPest() {
        // First, check if a drone is available
        if (!ensureDroneAvailable("check for pests")) {
            resetDroneCommandToggle();
            return;
        }

        // Find the Command Center container that contains the drone
        ItemContainer commandCenter = findCommandCenterContainer(activeDrone);
        if (commandCenter == null) {
            showError("Command Center Not Found", "Could not find Command Center. This should not happen.");
            resetDroneCommandToggle();
            return;
        }

        // 1. Find all "crop" items
        List<Item> cropItems = new ArrayList<>();
        findItemsByName("crop", farmRoot, cropItems); 

        // 2. Find containers that hold crop items
        List<ItemContainer> cropContainers = new ArrayList<>();
        for (Item cropItem : cropItems) {
            ItemContainer parentContainer = findParentContainer(cropItem, farmRoot);
            if (parentContainer != null && !cropContainers.contains(parentContainer)) {
                cropContainers.add(parentContainer);
            }
        }

        // 3. Create path
        List<Point2D> path = new ArrayList<>();
        path.add(getDroneCenter()); // Start from the drone's current position

        // 4. Visit each container holding crops
        for (ItemContainer container : cropContainers) {
            path.add(getItemCenter(container));
        }

        // 5. Get the center of the Command Center for return point
        Point2D commandCenterPoint = getItemCenter(commandCenter);
        path.add(commandCenterPoint); // Return to Command Center

        // 6. Generate notification message with crop status
        String notificationMessage;
        int cropCount = cropItems.size();
        if (cropCount == 0) {
            notificationMessage = "Pest check completed. No crops found on the farm.";
        } else {
            // Generate a status message about crop health
            String[] statusMessages = {
                "Pest check completed. " + cropCount + " crop(s) inspected. All crops are healthy. No pests detected.",
                "Pest check completed. " + cropCount + " crop(s) inspected. Crops are in good condition. No pest activity found.",
                "Pest check completed. " + cropCount + " crop(s) inspected. All crops are pest-free and thriving."
            };
            notificationMessage = statusMessages[(int)(Math.random() * statusMessages.length)];
        }

        // 7. Run the animation
        runDroneAnimation(path, () -> notify(notificationMessage));
        resetDroneCommandToggle();
    }
    
    private void handleGenerateMap() {
        // Generate/redraw the field map visualization
        redrawVisualization();
        notify("Map generated");
        resetDroneCommandToggle();
    }
    
    private void handleWater() {
        // First, check if a drone is available
        if (!ensureDroneAvailable("monitor water levels")) {
            resetDroneCommandToggle();
            return;
        }

        // Find the Command Center container that contains the drone
        ItemContainer commandCenter = findCommandCenterContainer(activeDrone);
        if (commandCenter == null) {
            showError("Command Center Not Found", "Could not find Command Center. This should not happen.");
            resetDroneCommandToggle();
            return;
        }

        // 1. Find all "water" items
        List<Item> waterItems = new ArrayList<>();
        findItemsByName("water", farmRoot, waterItems); 

        // 2. Find containers that hold water items
        List<ItemContainer> waterContainers = new ArrayList<>();
        for (Item waterItem : waterItems) {
            ItemContainer parentContainer = findParentContainer(waterItem, farmRoot);
            if (parentContainer != null && !waterContainers.contains(parentContainer)) {
                waterContainers.add(parentContainer);
            }
        }

        // 3. Create path
        List<Point2D> path = new ArrayList<>();
        path.add(getDroneCenter()); // Start from the drone's current position

        // 4. Visit each container holding water
        for (ItemContainer container : waterContainers) {
            path.add(getItemCenter(container));
        }

        // 5. Get the center of the Command Center for return point
        Point2D commandCenterPoint = getItemCenter(commandCenter);
        path.add(commandCenterPoint); // Return to Command Center

        // 6. Generate notification message
        String notificationMessage;
        if (waterContainers.isEmpty()) {
            notificationMessage = "Water level check completed. Water levels okay.";
        } else {
            notificationMessage = "Water level check completed. " + waterContainers.size() + 
                " water container(s) monitored. Water levels okay.";
        }

        // 7. Run the animation
        runDroneAnimation(path, () -> notify(notificationMessage));
        resetDroneCommandToggle();
    }

    private void handleLiveStock() {
        // First, check if a drone is available
        if (!ensureDroneAvailable("detect livestock")) {
            resetDroneCommandToggle();
            return;
        }

        // Find the Command Center container that contains the drone
        ItemContainer commandCenter = findCommandCenterContainer(activeDrone);
        if (commandCenter == null) {
            showError("Command Center Not Found", "Could not find Command Center. This should not happen.");
            resetDroneCommandToggle();
            return;
        }

        // 1. Find all "livestock" items
        List<Item> livestockItems = new ArrayList<>();
        findItemsByName("livestock", farmRoot, livestockItems); 

        // 2. Find containers that hold livestock items
        List<ItemContainer> livestockContainers = new ArrayList<>();
        for (Item livestockItem : livestockItems) {
            ItemContainer parentContainer = findParentContainer(livestockItem, farmRoot);
            if (parentContainer != null && !livestockContainers.contains(parentContainer)) {
                livestockContainers.add(parentContainer);
            }
        }

        // 3. Create path
        List<Point2D> path = new ArrayList<>();
        path.add(getDroneCenter()); // Start from the drone's current position

        // 4. Visit each container holding livestock
        for (ItemContainer container : livestockContainers) {
            path.add(getItemCenter(container));
        }

        // 5. Get the center of the Command Center for return point
        Point2D commandCenterPoint = getItemCenter(commandCenter);
        path.add(commandCenterPoint); // Return to Command Center

        // 6. Generate notification message with livestock count and status
        String notificationMessage;
        int livestockCount = livestockItems.size();
        if (livestockCount == 0) {
            notificationMessage = "Livestock detection completed. No livestock found on the farm.";
        } else {
            // Generate a professional status message indicating all livestock are accounted for
            notificationMessage = "Livestock detection completed. Total livestock count: " + livestockCount + 
                ". All animals are accounted for and in their designated locations. No escapes detected. Status: Secure.";
        }

        // 7. Run the animation
        runDroneAnimation(path, () -> notify(notificationMessage));
        resetDroneCommandToggle();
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
        resetDroneCommandToggle(); // Reset the radio button so it can be clicked again
    }
    
    private void handleCheckTemp() {
        // First, check if a drone is available
        if (!ensureDroneAvailable("check temperature")) {
            resetDroneCommandToggle();
            return;
        }

        // Find the Command Center container that contains the drone
        ItemContainer commandCenter = findCommandCenterContainer(activeDrone);
        if (commandCenter == null) {
            showError("Command Center Not Found", "Could not find Command Center. This should not happen.");
            resetDroneCommandToggle();
            return;
        }

        // Get the center of the map (farm root center)
        double mapCenterX = farmRoot.getWidth() / 2.0;
        double mapCenterY = farmRoot.getLength() / 2.0;
        Point2D mapCenter = new Point2D(mapCenterX, mapCenterY);

        // Get the center of the Command Center for return point
        Point2D commandCenterPoint = getItemCenter(commandCenter);

        // Generate a random realistic Fahrenheit temperature (30-100°F range)
        double randomTemp = 30.0 + Math.random() * 70.0; // Random between 30 and 100
        int tempFahrenheit = (int) Math.round(randomTemp);

        // Create path: current position -> map center -> command center
        List<Point2D> path = new ArrayList<>();
        path.add(getDroneCenter()); // Start from current position
        path.add(mapCenter); // Go to center of map
        path.add(commandCenterPoint); // Return to Command Center

        // Run the animation with temperature notification
        runDroneAnimation(path, () -> notify("Temperature: " + tempFahrenheit + "°F"));
        resetDroneCommandToggle();
    }
    
    private void handleTrackInventory() {
        // First, check if a drone is available
        if (!ensureDroneAvailable("track inventory")) {
            resetDroneCommandToggle();
            return;
        }

        // Find the Command Center container that contains the drone
        ItemContainer commandCenter = findCommandCenterContainer(activeDrone);
        if (commandCenter == null) {
            showError("Command Center Not Found", "Could not find Command Center. This should not happen.");
            resetDroneCommandToggle();
            return;
        }

        // Collect all items and containers (excluding the drone itself)
        List<Item> allItems = new ArrayList<>();
        List<ItemContainer> allContainers = new ArrayList<>();
        collectAllItemsAndContainers(farmRoot, allItems, allContainers);

        // Remove the drone from the list if it's included
        allItems.remove(activeDrone);
        // Note: Drone is already filtered out in collectAllItemsAndContainers, so no need to remove from containers

        // Check if anything was found
        if (allItems.isEmpty() && allContainers.isEmpty()) {
            notify("No items or containers found in inventory.");
            resetDroneCommandToggle();
            return;
        }

        // Get the center of the Command Center for return point
        Point2D commandCenterPoint = getItemCenter(commandCenter);

        // Create path: current position -> visit each item and container -> return to command center
        List<Point2D> path = new ArrayList<>();
        path.add(getDroneCenter()); // Start from current position

        // Add each item's center to the path
        for (Item item : allItems) {
            path.add(getItemCenter(item));
        }
        
        // Add each container's center to the path
        for (ItemContainer container : allContainers) {
            path.add(getItemCenter(container));
        }

        // Return to Command Center
        path.add(commandCenterPoint);

        // Count items and containers (already separated by collectAllItemsAndContainers)
        int itemCount = allItems.size();
        int containerCount = allContainers.size();

        // Run the animation with inventory notification
        runDroneAnimation(path, () -> notify("Inventory tracking completed. Items: " + itemCount + ", Containers: " + containerCount));
        resetDroneCommandToggle();
    }
    
    /**
     * Recursively collects all items and containers from the farm structure.
     * @param container The container to search in
     * @param items The list to add items to (non-container items)
     * @param containers The list to add containers to
     */
    private void collectAllItemsAndContainers(ItemContainer container, List<Item> items, List<ItemContainer> containers) {
        if (container == null || container.getItems() == null) {
            return;
        }

        // Add this container to the list (if it's not the farm root)
        if (container != farmRoot) {
            containers.add(container);
        }

        // Iterate through all items in the current container
        for (Item item : container.getItems()) {
            // Skip drones
            if (item instanceof Drone) {
                continue;
            }

            // If the item is a container, add it to containers list and search inside it recursively
            if (item instanceof ItemContainer) {
                ItemContainer itemContainer = (ItemContainer) item;
                containers.add(itemContainer);
                collectAllItemsAndContainers(itemContainer, items, containers);
            } else {
                // It's a regular item (not a container, not a drone)
                items.add(item);
            }
        }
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

        // Find the Command Center container that contains the drone
        ItemContainer commandCenter = findCommandCenterContainer(activeDrone);
        if (commandCenter == null) {
            showError("Command Center Not Found", "Could not find Command Center. This should not happen.");
            return;
        }

        double maxX = farmRoot.getWidth();
        double maxY = farmRoot.getLength();

        // Get the center of the Command Center for return point
        Point2D commandCenterPoint = getItemCenter(commandCenter);

        List<Point2D> path = new ArrayList<>();
        Point2D start = getDroneCenter();
        path.add(start);
        path.add(new Point2D(0, 0));
        path.add(new Point2D(maxX, 0));
        path.add(new Point2D(maxX, maxY));
        path.add(new Point2D(0, maxY));
        path.add(commandCenterPoint); // Return to Command Center instead of start position

        runDroneAnimation(path, () -> notify("Drone scan completed. Returned to Command Center."));
    }
    
    /**
     * Finds the Command Center container that contains the given drone.
     * Searches recursively through the farm structure for a container named "Command Center".
     */
    private ItemContainer findCommandCenterContainer(Item drone) {
        if (drone == null || farmRoot == null) {
            return null;
        }
        return findCommandCenterRecursive(drone, farmRoot);
    }
    
    /**
     * Recursively searches for the Command Center container (by name) that contains the drone.
     */
    private ItemContainer findCommandCenterRecursive(Item drone, ItemContainer container) {
        if (container == null) {
            return null;
        }
        
        // Check if this is the Command Center and it contains the drone
        if ("Command Center".equalsIgnoreCase(container.getName()) && container.getItems().contains(drone)) {
            return container;
        }
        
        // Recursively search in child containers
        for (Item item : container.getItems()) {
            if (item instanceof ItemContainer) {
                ItemContainer found = findCommandCenterRecursive(drone, (ItemContainer) item);
                if (found != null) {
                    return found;
                }
            }
        }
        
        return null;
    }
    
    /**
     * Checks if two rectangular items overlap in 2D space (X-Y plane).
     * @param x1 X coordinate of first item
     * @param y1 Y coordinate of first item
     * @param w1 Width of first item
     * @param l1 Length of first item
     * @param x2 X coordinate of second item
     * @param y2 Y coordinate of second item
     * @param w2 Width of second item
     * @param l2 Length of second item
     * @return true if the items overlap, false otherwise
     */
    private boolean itemsOverlap(double x1, double y1, double w1, double l1, 
                                  double x2, double y2, double w2, double l2) {
        // Check if rectangles overlap in 2D space
        return !(x1 + w1 <= x2 || x2 + w2 <= x1 || y1 + l1 <= y2 || y2 + l2 <= y1);
    }
    
    /**
     * Recursively finds the parent container of a given item.
     * @param item The item to find the parent of
     * @param searchRoot The container to search in
     * @return The parent container, or null if not found
     */
    private ItemContainer findParentContainer(Item item, ItemContainer searchRoot) {
        if (searchRoot == null || item == null) {
            return null;
        }
        
        // Check if this container directly contains the item
        if (searchRoot.getItems().contains(item)) {
            return searchRoot;
        }
        
        // Recursively search in child containers
        for (Item childItem : searchRoot.getItems()) {
            if (childItem instanceof ItemContainer) {
                ItemContainer found = findParentContainer(item, (ItemContainer) childItem);
                if (found != null) {
                    return found;
                }
            }
        }
        
        return null;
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