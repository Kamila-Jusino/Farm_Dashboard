package dashboard;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles saving and loading farm data to/from a file.
 * Uses a simple text-based format for persistence.
 */
public class DataPersistence {
    private static final String DATA_FILE = "farm_data.txt";
    
    /**
     * Saves the farm data to a file.
     * @param farmRoot The root container of the farm
     * @param activeDrone The active drone (can be null)
     * @return true if save was successful, false otherwise
     */
    public static boolean saveData(ItemContainer farmRoot, Drone activeDrone) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {
            // Save farm root
            saveContainer(writer, farmRoot, 0);
            
            // Save active drone reference if it exists
            if (activeDrone != null) {
                writer.println("DRONE:" + activeDrone.getName());
            } else {
                writer.println("DRONE:null");
            }
            
            return true;
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Recursively saves a container and all its items.
     */
    private static void saveContainer(PrintWriter writer, ItemContainer container, int depth) {
        String indent = "  ".repeat(depth);
        writer.println(indent + "CONTAINER:" + 
            container.getName() + ":" +
            container.getPrice() + ":" +
            container.getLocationX() + ":" +
            container.getLocationY() + ":" +
            container.getLength() + ":" +
            container.getWidth() + ":" +
            container.getHeight());
        
        // Save all items in this container
        for (Item item : container.getItems()) {
            if (item instanceof ItemContainer) {
                saveContainer(writer, (ItemContainer) item, depth + 1);
            } else if (item instanceof Drone) {
                saveItem(writer, item, "DRONE_ITEM", depth + 1);
            } else {
                saveItem(writer, item, "ITEM", depth + 1);
            }
        }
        
        writer.println(indent + "END_CONTAINER");
    }
    
    /**
     * Saves a simple item.
     */
    private static void saveItem(PrintWriter writer, Item item, String type, int depth) {
        String indent = "  ".repeat(depth);
        writer.println(indent + type + ":" +
            item.getName() + ":" +
            item.getPrice() + ":" +
            item.getLocationX() + ":" +
            item.getLocationY() + ":" +
            item.getLength() + ":" +
            item.getWidth() + ":" +
            item.getHeight());
    }
    
    /**
     * Loads farm data from a file.
     * @return A FarmData object containing the loaded farm root and drone reference, or null if load failed
     */
    public static FarmData loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return null;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(DATA_FILE))) {
            List<String> lines = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
            
            if (lines.isEmpty()) {
                return null;
            }
            
            // Find drone reference (should be at the end)
            String droneName = null;
            for (int i = lines.size() - 1; i >= 0; i--) {
                if (lines.get(i).startsWith("DRONE:")) {
                    String droneLine = lines.get(i).substring(6); // Remove "DRONE:"
                    if (!droneLine.equals("null")) {
                        droneName = droneLine;
                    }
                    lines.remove(i);
                    break;
                }
            }
            
            // Parse the farm structure
            ParseContext context = new ParseContext();
            context.lines = lines;
            context.index = 0;
            context.droneName = droneName;
            
            ItemContainer farmRoot = parseContainer(context, 0);
            
            if (farmRoot == null) {
                return null;
            }
            
            // Find the drone in the loaded structure
            Drone drone = null;
            if (droneName != null) {
                drone = findDroneByName(farmRoot, droneName);
            }
            
            return new FarmData(farmRoot, drone);
        } catch (IOException e) {
            System.err.println("Error loading data: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Recursively parses a container from the file.
     */
    private static ItemContainer parseContainer(ParseContext context, int expectedDepth) {
        if (context.index >= context.lines.size()) {
            return null;
        }
        
        String line = context.lines.get(context.index).trim();
        
        // Check if this is a container line
        if (!line.startsWith("CONTAINER:")) {
            return null;
        }
        
        // Parse container data
        String[] parts = line.substring(10).split(":"); // Remove "CONTAINER:"
        if (parts.length != 7) {
            return null;
        }
        
        String name = parts[0];
        double price = Double.parseDouble(parts[1]);
        double x = Double.parseDouble(parts[2]);
        double y = Double.parseDouble(parts[3]);
        double length = Double.parseDouble(parts[4]);
        double width = Double.parseDouble(parts[5]);
        double height = Double.parseDouble(parts[6]);
        
        ItemContainer container = new ItemContainer(name, price, x, y, length, width, height);
        context.index++;
        
        // Parse items until we hit END_CONTAINER
        while (context.index < context.lines.size()) {
            line = context.lines.get(context.index).trim();
            
            if (line.equals("END_CONTAINER")) {
                context.index++;
                break;
            }
            
            if (line.startsWith("CONTAINER:")) {
                // Nested container
                ItemContainer nested = parseContainer(context, expectedDepth + 1);
                if (nested != null) {
                    container.addItemContainer(nested);
                }
            } else if (line.startsWith("ITEM:") || line.startsWith("DRONE_ITEM:")) {
                // Simple item or drone item
                Item item = parseItem(line);
                if (item != null) {
                    container.addItem(item);
                }
                context.index++;
            } else {
                context.index++;
            }
        }
        
        return container;
    }
    
    /**
     * Parses a simple item from a line.
     */
    private static Item parseItem(String line) {
        String type = line.startsWith("DRONE_ITEM:") ? "DRONE_ITEM" : "ITEM";
        String data = line.substring(type.length() + 1); // Remove "ITEM:" or "DRONE_ITEM:"
        
        String[] parts = data.split(":");
        if (parts.length != 7) {
            return null;
        }
        
        String name = parts[0];
        double price = Double.parseDouble(parts[1]);
        double x = Double.parseDouble(parts[2]);
        double y = Double.parseDouble(parts[3]);
        double length = Double.parseDouble(parts[4]);
        double width = Double.parseDouble(parts[5]);
        double height = Double.parseDouble(parts[6]);
        
        if (type.equals("DRONE_ITEM")) {
            return new Drone(name, price, x, y, length, width, height);
        } else {
            return new SimpleItem(name, price, x, y, length, width, height);
        }
    }
    
    /**
     * Recursively finds a drone by name in the farm structure.
     */
    private static Drone findDroneByName(ItemContainer container, String droneName) {
        for (Item item : container.getItems()) {
            if (item instanceof Drone && item.getName().equals(droneName)) {
                return (Drone) item;
            } else if (item instanceof ItemContainer) {
                Drone found = findDroneByName((ItemContainer) item, droneName);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
    
    /**
     * Helper class to track parsing context.
     */
    private static class ParseContext {
        List<String> lines;
        int index;
        @SuppressWarnings("unused")
        String droneName; // Used to pass drone name to findDroneByName
    }
    
    /**
     * Data class to hold loaded farm data.
     */
    public static class FarmData {
        public final ItemContainer farmRoot;
        public final Drone activeDrone;
        
        public FarmData(ItemContainer farmRoot, Drone activeDrone) {
            this.farmRoot = farmRoot;
            this.activeDrone = activeDrone;
        }
    }
}

