package dashboard;

/**
 * Concrete, non-container item for the farm (leaf in the Composite pattern).
 * Examples: cow, tractor, tiller, soy crop, milk storage, etc.
 */
public class SimpleItem extends Item {

    public SimpleItem(String name, double price, double locationX, double locationY,
                      double length, double width, double height) {
        super(name, price, locationX, locationY, length, width, height);
    }

    @Override
    public void displayInfo() {
        System.out.println("Item: " + name + " ($" + price + ")");
        System.out.println("  Location: (" + locationX + ", " + locationY + ")");
        System.out.println("  Dimensions: " + length + " x " + width + " x " + height);
    }

    @Override
    public void visualize() {
        // Placeholder: visualization will be done by Visualization class using item properties
        System.out.println("Visualize item: " + name);
    }
}
