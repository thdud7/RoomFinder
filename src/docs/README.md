# RoomMap – Map-Based Studio & Off-Campus Review Manager

> Java Swing assignment project  
> Designed to run with nothing more than **JDK + IntelliJ**.

---

## 1. Project Overview

**RoomMap** is a GUI application that lets you browse studio/off-campus housing reviews on top of a campus map.  
Picking a zone on the map reveals every review connected to that area along with detailed information.

All data lives in local **JSON files**, so no DB server or environment setup is required.  
The goal is for the instructor to simply import the project and run `Main` for everything to work.

---

## 2. Key Features

- Manage the campus neighborhood by dividing it into multiple **zones**
- Show the **review list** per zone
- Display **detailed information** when a review is selected
- Stored review fields:
  - Rating (1–5)
  - Deposit, monthly rent, and whether maintenance is included
  - Textual review content
  - Author nickname & user ID
  - Created date
  - Optional image paths (any number)
- Data is persisted in:
  - `zones.json`
  - `reviews.json`
  - `users.json`

---

## 3. Assignment Constraints

The project was built to satisfy the rules of a **Java application programming / Swing assignment**.

### 3.1. Environment & Execution

- To honor the “no extra installation” rule:
  - No external DBMS such as MySQL, MariaDB, Oracle, PostgreSQL, MongoDB, etc.
  - No Tomcat, Spring Boot, or other standalone servers
  - No Docker or extra environment setup
- Expected run steps:
  - Import the project in IntelliJ
  - Run the `Main` class
  - Everything works without DB/port/account configuration

### 3.2. Data Storage Constraints

- The “database” must be **file-based JSON**
  - `src/main/resources/data/` holds `users.json`, `zones.json`, `reviews.json`
  - Java file I/O reads and writes directly
- Absolutely no network calls to external DB servers
- JSON acts as the local, file-based database

### 3.3. Library / API Usage

- Implementation sticks to **Java standard libs + Swing**
- JSON handling approaches:
  - Prefer lightweight parsing or simple `java.util` / `java.io` utilities
  - If Gson/Jackson is required, bundle the jars directly in the project so it still runs without extra installs
- No dependency on external web APIs, cloud services, or online DBs

### 3.4. Networking / Threads

- Networking/threads are optional, but if used they must run locally without new ports or servers
- Core features (review CRUD, screen navigation) rely solely on local GUI + file I/O

---

## 4. Tech Stack

- Language: **Java**
- GUI: **Java Swing**
- Build tool: IntelliJ Gradle/Maven or a plain IntelliJ project (depends on the class format)
- Data storage: **JSON files (file-based “database”)**
- Deployment/run: launch the `Main` class and the full feature set becomes available

---

## 5. Project Layout (Example)

```text
project-root/
  src/main/java/
    Main.java
    controller/
      ZoneController.java
      ReviewController.java
      UserController.java
    service/
      ZoneService.java
      ReviewService.java
      UserService.java
    repository/
      ZoneRepository.java
      ReviewRepository.java
      UserRepository.java
    model/
      Zone.java
      Review.java
      User.java
  src/main/resources/
    data/
      users.json
      zones.json
      reviews.json
    images/
      map.png
      ...
  README.md
  RoomMap_ERD.md
```

- `model`: plain data classes (User, Zone, Review)
- `repository`: reads/writes JSON files
- `service`: business logic (validation, sorting, average rating calc, etc.)
- `controller`: connects Swing events to service calls
- `resources/data`: actual JSON “database” files
- `images`: map image plus review photos and other assets

---

## 6. Data Model (Summary)

See **`ERD.md`** for the full details.

- `User` – review author
- `Zone` – geographic area shown on the map
- `Review` – feedback tied to a zone and a user

Relationships:

- `User 1 : N Review`
- `Zone 1 : N Review`

---

## 7. Running the App (IntelliJ)

1. Choose **Open Project** or **Import Project** in IntelliJ
2. Select the project root folder
3. Configure the JDK requested in the class (e.g., Java 8/11/17)
4. Open the `Main` class
5. Hit Run ▶

No extra steps (DB install, server launch, etc.) are required—the GUI shows up immediately.

---

## 8. Implementation Guidelines

- **Do not connect an external DB server**
- **Persist data using the JSON files only**
- Stick with Swing (do not mix in JavaFX or other GUI frameworks for this assignment)
- Keep the app free of pre-run setup:
  - No environment variables, PATH tweaks, or similar requirements
- Within the code:
  - Avoid DB URLs, credentials, or unused networking artifacts
  - If you add networking, double-check the assignment rules and keep the core experience fully offline

---

This README plus `ERD.md` should give new contributors everything they need to understand the structure, constraints, and acceptable implementation choices.

---

## 9. Login Feature

- The app opens with `LandingFrame`, showing the RoomFinder logo and a “Log In” button that launches a modal login panel.
- Only accounts stored in `src/main/resources/data/users.json` are valid; each entry contains `id`, `password`, `nickname`, and `createdAt`.
- Example accounts:
  - `ID 8347 / password pass8347`
  - `ID 1290 / password catlover`
- After successful login the app navigates to `HomeFrame` (map view), and future review submissions auto-fill the current account information.
