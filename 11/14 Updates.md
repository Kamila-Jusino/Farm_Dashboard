# PLAN.md
## Dashboard UI Implementation Plan
### AI Generated!!!! -- Feel free to correct or add on

---

## 1. Overview
This document outlines the implementation requirements for each UI block in the dashboard’s left-side panel and the central visualization pane. It distinguishes between components already completed in Scene Builder and the logic required in Java code. This file serves as a development roadmap as the project transitions from UI layout to full functionality.

---

## 2. TreeView Block

### ✔ Completed in Scene Builder
- TreeView placed in left panel
- `fx:id="treeView"` assigned
- Positioned inside a VBox

### ❗ Required in Code
- Implement Composite Pattern classes (`FarmNode`, `FarmItem`, `FarmContainer`)
- Construct root and child nodes programmatically
- Populate the TreeView from the model
- Add selection listeners
- Update TreeView dynamically when nodes are:
  - Added
  - Deleted
  - Renamed
  - Moved
  - Resized
- Synchronize TreeView selection with:
  - Visualization highlight
  - Available actions (enable/disable buttons)

---

## 3. Item Commands Panel (VBox)

### ✔ Completed in Scene Builder
- VBox created with label **Item Commands**
- Buttons added (Change Name, Change Price, Delete Item, etc.)
- All `fx:id` values assigned

### ❗ Required in Code
- Implement `onAction` handlers for all buttons
- Bind actions to currently selected TreeView item
- Add dialogs for editing:
  - Name
  - Price
  - Dimensions (L/W/H)
  - Location (X/Y)
- Refresh TreeView and visualization after updates
- Validate operations (item-only actions should not apply to containers)

---

## 4. Container Commands Panel (VBox)

### ✔ Completed in Scene Builder
- VBox created with label **Container Commands**
- Buttons added (Add Item, Add Container, Delete Container, Resize Container)
- All `fx:id` values assigned

### ❗ Required in Code
- Implement creation logic for:
  - Buildings
  - Rooms
  - Storage units
- Integrate all containers into Composite Pattern structure
- Update TreeView and visualization on all container operations
- Validate container actions:
  - Prevent deletion of root container
  - Confirm destructive actions
- Implement resizing and relocation functionality

---

## 5. Drone Command Panel (VBox)

### ✔ Completed in Scene Builder
- VBox created with label **Drone Commands**
- Buttons or radio buttons added
- `fx:id` values assigned

### ❗ Required in Code
- Instantiate the Drone within the Composite structure
- Implement drone behaviors:
  - `goToItem()` → Move drone to selected item’s coordinates
  - `scanFarm()` → Perform grid/zig-zag scanning animation
- Update visualization during drone movement
- Disable drone commands when drone is not available

---

## 6. Visualization Panel (Center Pane)

### ✔ Completed in Scene Builder
- Pane/Canvas added as main display area
- Preferred size set properly (e.g., 800×600)
- `fx:id="visualizationPane"` assigned

### ❗ Required in Code
- Implement `draw()` method to paint:
  - Items (rectangles, icons)
  - Containers (scaled structures)
  - Drone (circle/icon)
- Clear and redraw on every state change:
  - Item added/moved/resized
  - Container modified
  - TreeView selection changes
  - Drone animations
- Apply highlighting for selected TreeView items

---

## 7. Root VBox (Left Panel)

### ✔ Completed in Scene Builder
- All VBoxes arranged in correct vertical layout
- Padding, spacing, alignment configured properly

### ❗ Required in Code
- No additional logic required beyond referencing subcomponents

---

## 8. Summary of Remaining Work

### Core Code Tasks:(may not be accurate)
- Implement Composite Pattern model classes
- Implement Singleton dashboard window
- Populate and manage TreeView dynamically
- Add full button logic for items/containers
- Implement drag-free visualization rendering
- Implement drone animations and movement
- Ensure all updates sync across:
  - Data model
  - TreeView
  - Visualization window
