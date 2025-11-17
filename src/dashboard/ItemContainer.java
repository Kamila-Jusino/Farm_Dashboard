package dashboard;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;


public class ItemContainer extends Item {

    private List<Item> items = new ArrayList<>();

    public ItemContainer(String name, double price, double locationX, double locationY, double length, double width, double height) {
        super(name, price, locationX, locationY, length, width, height);
    }

    public void addComponent(Item component) {
        items.add(component);
    }

    public void removeComponent(Item component) {
        items.remove(component);
    }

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
    
    public void changeName(String newName) { setName(newName); }
    public void changePrice(double newPrice) { setPrice(newPrice); }
    public void changeLocation(double x, double y) { setLocationX(x); setLocationY(y); }
    public void changeDimensions(double length, double width, double height) {
        setLength(length);
        setWidth(width);
        setHeight(height);
    }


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
        System.out.println("Visualizing container: " + name);
    }
}

