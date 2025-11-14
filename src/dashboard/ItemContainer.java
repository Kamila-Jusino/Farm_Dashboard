package dashboard;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

/**
 * Represents an item-container on the farm (e.g., Barn, Storage Building, Room).
 * 
 * ItemContainer extends Item and can hold a collection of other Items,
 * including both individual items and other item-containers.
 * 
 * Implements the Composite design pattern.
 */
public class ItemContainer extends Item {

    private List<Item> items = new ArrayList<>();

    public ItemContainer(String name, double price, double locationX, double locationY, double length, double width, double height) {
        super(name, price, locationX, locationY, length, width, height);
    }

    // =======================
    // Composite Management Methods
    // =======================
    
    /**
     * Adds an item or item-container to this container.
     */
    public void addComponent(Item component) {
        items.add(component);
    }

    /**
     * Removes an item or item-container from this container.
     */
    public void removeComponent(Item component) {
        items.remove(component);
    }

    /**
     * Returns all items inside this container.
     */
    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }
    
    public void addItem(Item item) {
    	addComponent(item);
    }
    
    public void deleteItem(Item item) {
    	removeComponent(item);
    }
    
    public void addItemContainer(ItemContainer container) {
    	addComponent(container);
    }
    
    public void deleteItemContainer(ItemContainer container) {
    	removeComponent(container);
    }
    

    // =======================
    // Command Operations
    // =======================

    public void changeName(String newName) { setName(newName); }
    public void changePrice(double newPrice) { setPrice(newPrice); }
    public void changeLocation(double x, double y) { setLocationX(x); setLocationY(y); }
    public void changeDimensions(double length, double width, double height) {
        setLength(length);
        setWidth(width);
        setHeight(height);
    }

    // =======================
    // Abstract Method Implementations
    // =======================

    @Override
    public void displayInfo() {
        System.out.println("Container: " + name + " ($" + price + ")");
        System.out.println("  Location: (" + locationX + ", " + locationY + ")");
        System.out.println("  Dimensions: " + length + " x " + width + " x " + height);
        System.out.println("  Contains: " + items.size() + " items");
        
        for (Item item : items) {
            item.displayInfo();
        }
    }

    @Override
    public void visualize() {
        // Visualization logic placeholder
        // Later, this will draw a rectangle or outline on the JavaFX Canvas
        System.out.println("Visualizing container: " + name);
    }
}
