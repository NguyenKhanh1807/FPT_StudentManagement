# 🧩 FPT_ManagementStudent

> Java-based Student Management System (CLI + Web UI)
>
> Developed as a simple CRUD demo project for practicing Java fundamentals, object-oriented design, and minimal web API using native HttpServer.

---

## Features

| Feature | Description |
|----------|--------------|
| **Insert** | Add new student with ID, Name, Year of Birth, and Major |
| **Update** | Modify Name and/or Year of Birth by Student ID |
| **Delete (upcoming)** | Remove one or all students by ID or Major |
| **Search (upcoming)** | Find students by ID or partial Name |
| **UI Integration** | Simple responsive web UI (HTML/CSS/JS) served from backend |
| **Backend** | Lightweight HTTP REST API using `com.sun.net.httpserver.HttpServer` |
| **No external dependencies** | Fully self-contained Java code, easy to run anywhere |
| **Modular structure** | Cleanly separated model, repository, server, and UI components |

---

## How It Works

### 🔹 1. Backend (Java)
The `StudentApiServer` class provides REST endpoints:

| Method | Endpoint | Description |
|--------|-----------|-------------|
| `POST` | `/api/students` | Insert new student |
| `PUT`  | `/api/students/{id}` | Update student info |
| *(Next)* | `GET`, `DELETE` | Search & delete |

Students are stored temporarily in memory (a `ConcurrentHashMap`), making this ideal for demo or prototype environments.

### 🔹 2. Frontend (HTML/JS)
Located in `src/main/resources/public/` — served directly from backend.

- Fully responsive layout (Grid-based, dark/light theme adaptive)
- Includes real-time log window
- Dynamic toast notifications for success/error
- Styled with modern gradients & smooth interactions

### 🔹 3. Run Flow

```bash
mvn -q -DskipTests package
java -cp target/FPT_ManagementStudent-1.0-SNAPSHOT.jar org.app.Main
Then open browser: http://localhost:8080

⚙️ Environment Setup
Tool	Version
JDK	17+
Maven	3.8+
IDE	IntelliJ IDEA / VS Code / Eclipse

💡 Future Improvements
+ Implement Search and Delete
+ Save data to CSV / SQLite (persistence)
+ Add unit tests (JUnit)
+ Enhance UI with student list table
+ Deploy via Docker + GitHub Actions