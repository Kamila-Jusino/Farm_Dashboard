package dashboard;

public class Drone extends Item {

    public Drone(String name, double price, double x, double y, double length, double width, double height) {
        super(name, price, x, y, length, width, height);
    }

    public void flyTo(double targetX, double targetY) {
        System.out.println("Drone flying from (" + locationX + ", " + locationY + ") to (" + targetX + ", " + targetY + ")");
        this.locationX = targetX;
        this.locationY = targetY;
    }

    @Override
    public void displayInfo() {
        System.out.println("Drone: " + name + " at (" + locationX + ", " + locationY + ")");
    }

    @Override
    public void visualize() {
        // TEMPORARY placeholder — UI team will overwrite later
        System.out.println("Visualizing drone: " + name);
    }
}
