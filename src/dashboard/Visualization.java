package dashboard;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Responsible for rendering the farm plan view and drone marker
 * on top of the JavaFX canvas.
 */
public class Visualization {
    private static final double DRONE_RADIUS = 6.0;

    private final Canvas canvas;
    private final double yScale;
    private final double xScale;

    public Visualization(Canvas canvas) {
        this.canvas = canvas;
        double farmWidth = 1000.0;
        double farmHeight = 1000.0;
        this.yScale = canvas.getHeight() / farmHeight;
        this.xScale = canvas.getWidth() / farmWidth;
    }

    /**
     * Clears the canvas and draws the entire farm along with the drone marker.
     */
    public void renderFarm(ItemContainer root, Item drone) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.ALICEBLUE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        if (root != null) {
            drawItems(gc, root, 0.0, 0.0);
        }

        if (drone != null) {
            drawDrone(gc, drone);
        }
    }

    private void drawItems(GraphicsContext gc, Item item, double containerX, double containerY) {
        if (item instanceof Drone) {
            return; 
        }
        double globalX = containerX + item.getLocationX();
        double globalY = containerY + item.getLocationY();
        double x = globalX * xScale;
        double y = globalY * yScale;
        double w = item.getWidth() + xScale;
        double h = item.getLength() * yScale;
        gc.setStroke(item instanceof ItemContainer ? Color.SLATEGRAY : Color.ROYALBLUE);
        gc.setLineWidth(item instanceof ItemContainer ? 2 : 1);
        gc.strokeRect(x, y, w, h);
        gc.setFill(Color.DIMGRAY);
        gc.fillText(item.getName(), x + 4, y + 14);

        if (item instanceof ItemContainer container) {
            for (Item child : container.getItems()) {
                drawItems(gc, child, globalX, globalY);
            }
        }
    }

    private void drawDrone(GraphicsContext gc, Item drone) {
        double centerX = (drone.getLocationX() + (drone.getWidth() / 2.0)) * xScale;
        double centerY = (drone.getLocationY() + (drone.getLength() / 2.0)) * yScale;

        gc.setFill(Color.ORANGE);
        gc.fillOval(centerX - DRONE_RADIUS, centerY - DRONE_RADIUS, DRONE_RADIUS * 2, DRONE_RADIUS * 2);
        gc.setStroke(Color.BLACK);
        gc.strokeOval(centerX - DRONE_RADIUS, centerY - DRONE_RADIUS, DRONE_RADIUS * 2, DRONE_RADIUS * 2);
        gc.setFill(Color.BLACK);
        gc.fillText(drone.getName(), centerX + DRONE_RADIUS + 2, centerY + 4);
    }
}
