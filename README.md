# Deadlock Detection & Resolution Visualizer

A JavaFX application for detecting and resolving deadlocks in a multi-process, multi-resource system.

## Team Roles

- **Role 1 & 5:** Controller + UI Integration
- **Role 2:** Graph Visualization
- **Role 3:** Data Models
- **Role 4 & 5:** Deadlock Detection & Resolution Algorithms

## Setup

1. Install JDK 21: https://adoptium.net/
2. Set `JAVA_HOME` to JDK 21 path and add `%JAVA_HOME%\bin` to PATH
3. Run: `.\gradlew.bat run`

## Project Structure

```
deadlock-project/
├── src/main/java/com/team/deadlock/
│   ├── Main.java
│   ├── model/
│   ├── algorithm/
│   ├── view/
│   └── controller/
├── src/main/resources/
│   ├── dashboard.fxml
│   └── styles.css
├── build.gradle
└── settings.gradle
```