package dashboard;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.List;

public class Visualization {
    private Canvas canvas;

    public Visualization(Canvas canvas) {
        this.canvas = canvas;
    }

    public void drawItems(List<Item> items) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.setStroke(Color.GREEN);

        for (Item item : items) {
            gc.strokeRect(item.getLocationX(), item.getLocationY(), item.getWidth(), item.getLength());
        }
    }
}
