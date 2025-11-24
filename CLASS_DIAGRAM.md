# Farm Dashboard - Class Diagram

## PlantUML Format
See `CLASS_DIAGRAM.puml` for the full PlantUML diagram.

## Mermaid Format

```mermaid
classDiagram
    class Item {
        <<abstract>>
        -String name
        -double price
        -double locationX
        -double locationY
        -double length
        -double width
        -double height
        +getName() String
        +setName(String) void
        +getPrice() double
        +setPrice(double) void
        +getLocationX() double
        +setLocationX(double) void
        +getLocationY() double
        +setLocationY(double) void
        +getLength() double
        +setLength(double) void
        +getWidth() double
        +setWidth(double) void
        +getHeight() double
        +setHeight(double) void
        +displayInfo()* void
        +visualize()* void
    }

    class SimpleItem {
        +SimpleItem(...)
        +displayInfo() void
        +visualize() void
    }

    class ItemContainer {
        -List~Item~ items
        +ItemContainer(...)
        +addComponent(Item) void
        +removeComponent(Item) void
        +getItems() List~Item~
        +addItem(Item) void
        +deleteItem(Item) void
        +addItemContainer(ItemContainer) void
        +deleteItemContainer(ItemContainer) void
        +changeName(String) void
        +changePrice(double) void
        +changeLocation(double, double) void
        +changeDimensions(double, double, double) void
        +displayInfo() void
        +visualize() void
    }

    class Drone {
        +Drone(...)
        +flyTo(double, double) void
        +displayInfo() void
        +visualize() void
    }

    class Dashboard {
        -static Dashboard instance
        -Stage primaryStage
        +Dashboard()
        +getInstance()$ Dashboard
        +start(Stage) void
        +getPrimaryStage() Stage
        +main(String[])$ void
    }

    class Controller {
        -TreeView~String~ treeView
        -ItemContainer farmRoot
        -Drone activeDrone
        -Visualization visualization
        -Map~TreeItem~Item~ treeItemMap
        -Timeline droneTimeline
        +initialize() void
        +setScene(Scene) void
        -handleItemCommand(String, TreeItem) void
        -handleContainerCommand(String, TreeItem) void
        -handleRename(Item, TreeItem) void
        -handleChangeLocation(Item) void
        -handleChangePrice(Item) void
        -handleChangeDimensions(Item) void
        -handleAddItem(ItemContainer, TreeItem) void
        -handleAddItemContainer(ItemContainer, TreeItem) void
        -handleDelete(TreeItem, Item) void
        -animateDroneVisit(Item) void
        -animateFarmScan() void
        -runDroneAnimation(List, Runnable) void
        -redrawVisualization() void
        -saveData() void
    }

    class Visualization {
        -Canvas canvas
        -double xScale
        -double yScale
        +Visualization(Canvas)
        +renderFarm(ItemContainer, Item) void
        -drawItems(GraphicsContext, Item, double, double) void
        -drawDrone(GraphicsContext, Item) void
    }

    class DataPersistence {
        -static String DATA_FILE
        +saveData(ItemContainer, Drone)$ boolean
        +loadData()$ FarmData
        -saveContainer(PrintWriter, ItemContainer, int)$ void
        -saveItem(PrintWriter, Item, String, int)$ void
        -parseContainer(ParseContext, int)$ ItemContainer
        -parseItem(String)$ Item
        -findDroneByName(ItemContainer, String)$ Drone
    }

    class FarmData {
        +ItemContainer farmRoot
        +Drone activeDrone
        +FarmData(ItemContainer, Drone)
    }

    class ParseContext {
        -List~String~ lines
        -int index
        -String droneName
    }

    %% Inheritance
    Item <|-- SimpleItem
    Item <|-- ItemContainer
    Item <|-- Drone

    %% Composition
    ItemContainer "1" *-- "0..*" Item : contains

    %% Associations
    Controller --> ItemContainer : uses
    Controller --> Drone : uses
    Controller --> Visualization : uses
    Controller --> DataPersistence : uses
    Dashboard --> Controller : creates
    Visualization --> ItemContainer : renders
    Visualization --> Item : renders
    Visualization --> Drone : renders
    DataPersistence --> ItemContainer : saves/loads
    DataPersistence --> Drone : saves/loads
    DataPersistence ..> FarmData : creates
    DataPersistence ..> ParseContext : uses
```

## Design Patterns Used

1. **Composite Pattern**: `ItemContainer` implements the Composite pattern, allowing it to contain both `Item` objects and other `ItemContainer` objects, creating a tree structure.

2. **Singleton Pattern**: `Dashboard` class uses the Singleton pattern to ensure only one instance exists throughout the application lifecycle.

3. **Template Method Pattern**: `Item` abstract class defines the template with abstract methods `displayInfo()` and `visualize()` that are implemented by subclasses.

## Key Relationships

- **Item** is the abstract base class for all farm items
- **SimpleItem**, **ItemContainer**, and **Drone** all extend **Item**
- **ItemContainer** can contain multiple **Item** objects (composition)
- **Controller** coordinates between the UI, data model, and visualization
- **Visualization** handles rendering of the farm layout and drone
- **DataPersistence** handles saving and loading farm data to/from files

