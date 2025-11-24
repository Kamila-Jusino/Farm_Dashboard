# FarmDashboard Project
CS 420 – Software Engineering – Fall 2025  
University of Alabama at Birmingham

---

## Project Description
FarmDashboard is a JavaFX application that allows farmers to add, organize, and view farm assets such as livestock, buildings, equipment, and supplies through an interactive dashboard interface.

This project is built in:
- Java 24
- JavaFX
- Eclipse IDE
- GitLab 
- SceneBuilder

---

## Getting Started 

### Cloning the Repository
You can clone the project using HTTPS:

```
https://code.rc.uab.edu/ksjusino/farmdashboard.git
```

### Eclipse Instructions
1. In Eclipse:  
   File → Import → Git → Projects from Git → Clone URI
2. Paste the URL above.
3. Enter your GitLab username + access token.
4. Select the `main` branch.
5. Finish to import the project into Eclipse.

---

## Keeping Your Project Updated
Before working each day:

Right-click the project → Team → Pull

This ensures you have the latest version before making changes.

---

## Making Code Changes

After editing files:

1. Right-click project → Team → Commit
2. Write a meaningful commit message (ex: “Added ItemController logic”)
3. Commit your changes locally.

---

## Pushing Your Changes
After committing:

Right-click project → Team → Push to Upstream

Your changes will appear in the GitLab remote repository.

---

## Working With Branches (Recommended Method)
Avoid breaking the `main` branch by creating feature branches.

### To create a new branch:
Team → Switch To → New Branch

Examples:
- `feature/add-drone-logic`
- `fix/item-container-bug`
- `ui/dashboard-layout`

### After finishing your work:
Create a Merge Request in GitLab:
- Source: your branch  
- Target: `main`  
- Add a short description of what you changed.

---

## Files You Should NOT Commit
These are already protected by the `.gitignore`:

- `/bin/`
- `.class` compiled files
- `.settings/`
- temporary or OS files

Only commit source code and project files, never build output.

## Configuring JavaFX (Required to Run the Project)

### Step 1: Add the JavaFX JARs  
If Eclipse does not automatically load them:

1. Download the JavaFX SDK from https://openjfx.io  
2. Extract it somewhere on your system (for example: `C:/javafx-sdk-24/`)  
3. Right-click the project → **Build Path → Configure Build Path**  
4. Go to the **Libraries** tab  
5. Select **Classpath → Add External JARs…**  
6. Navigate to the JavaFX SDK `lib` folder:  
   `C:/javafx-sdk-24/lib/`  
7. Select **all** `.jar` files inside the folder  
8. Click **Apply and Close**

### Step 2: Add VM Arguments (Required)

1. Right-click the project → **Run As → Run Configurations**  
2. Select your Java application configuration  
3. Open the **Arguments** tab  
4. Under **VM Arguments**, paste (update the path as needed):

---
## Visuals (Coming Soon)
This section will include:
- Screenshots
- UI previews
- Optional demo GIFs or screen recordings

---

## Team Members

| Name               | Role / Contribution (TBD) |
|--------------------|----------------------------|
| Daniel Bockstege   | UML Diagram + Radio Buttons|
| Patrick Davis      | Composite + visulization  |
| Hao Phung          | Animation |
| Kamila Jusino      | Singleton + Dashboard + Functionality|

Team members may update their own roles as the project progresses.

---

## License
This project is for academic use under UAB course CS 420 guidelines.

---

## Notes
If you need help with Git, JavaFX setup, or Eclipse configuration, reach out or check the GitLab Wiki. 
