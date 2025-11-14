package dashboard;

/**
 * Abstract base class representing a general Item on the farm.
 * 
 * Both individual farm items (e.g., tractors, cows) and item-containers
 * (e.g., barns, storage buildings) will extend this class.
 * 
 * Implements the foundation for the Composite design pattern.
 */
public abstract class Item implements ItemContainer{
    protected String name;
    protected double price;
    protected double locationX;
    protected double locationY;
    protected double length;
    protected double width;
    protected double height;

    public Item(String name, double price, double locationX, double locationY, double length, double width, double height) {
        this.name = name;
        this.price = price;
        this.locationX = locationX;
        this.locationY = locationY;
        this.length = length;
        this.width = width;
        this.height = height;
    }

    // =======================
    // Common Getters & Setters
    // =======================
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getLocationX() { return locationX; }
    public void setLocationX(double locationX) { this.locationX = locationX; }

    public double getLocationY() { return locationY; }
    public void setLocationY(double locationY) { this.locationY = locationY; }

    public double getLength() { return length; }
    public void setLength(double length) { this.length = length; }

    public double getWidth() { return width; }
    public void setWidth(double width) { this.width = width; }

    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }

    // =======================
    // Abstract Methods
    // =======================
    /**
     * Displays item information (for console debug or testing).
     */
    public abstract void displayInfo();

    /**
     * Visualization method placeholder.
     * Concrete classes will implement how the item should be drawn on the dashboard.
     */
    public abstract void visualize();
}
