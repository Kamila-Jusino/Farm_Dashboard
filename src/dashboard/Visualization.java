package dashboard;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;


public class Visualization {
    private Canvas canvas;
    private double yScale;
    private double xScale;
    public Visualization(Canvas canvas) {
        this.canvas = canvas;
        double farmWidth = 1000.0;
        double farmHeight = 1000.0;
        this.yScale = canvas.getHeight() / farmHeight;
        this.xScale = canvas.getWidth() / farmWidth;
    }
    public void clearVisual(ItemContainer root) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        drawItems(root);
    }
    public void drawItems(Item items) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setStroke(Color.BLACK);
        gc.strokeRect(items.getLocationX() * xScale, items.getLocationY() * yScale, items.getWidth() * xScale, items.getLength() * yScale);
        gc.fillText(items.getName(), items.getLocationX() * xScale + 3, items.getLocationY() * yScale + 12);
        if (items instanceof ItemContainer container) {
            for (Item child : container.getItems()) {
                drawItems(child);
            }
        }
    }
}
