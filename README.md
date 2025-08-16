# Sample Distribution System - Java Version

This is the Java version of the Sample Distribution System, converted from the original Python/Flask implementation.

## Requirements

- Java 21 or later
- Maven 3.6 or later

## Running the Application

### Web Version (Spring Boot)
```bash
./run-web.sh
```
This starts the web application on http://localhost:5000

### Desktop GUI Version (Swing)
```bash
./run-gui.sh
```
This starts the desktop application with embedded web interface

### Manual Build and Run

#### Web Application
```bash
mvn clean compile
mvn spring-boot:run
```

#### GUI Application
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.sampledistribution.gui.DesktopApplication"
```

## Building JAR Files

### Standard Web JAR
```bash
mvn clean package
java -jar target/sample-distribution-system-1.0.2.jar
```

### Standalone GUI JAR
```bash
mvn clean package -P gui
java -jar target/sample-distribution-system-1.0.2-gui-standalone.jar
```

## Features

- **Initialize Experiments**: Create sample distributions with custom group counts
- **Redistribute Groups**: Split groups into subgroups across multiple stages (up to 4 stages)
- **Export Data**: Download distribution results as text files
- **Interactive Interface**: Web-based UI with real-time validation
- **Desktop GUI**: Native Swing application with embedded web interface

## Architecture

- **Spring Boot 3.2.1**: Web framework and application container
- **Thymeleaf**: Template engine for HTML rendering
- **Swing**: Native desktop GUI framework
- **Maven**: Build and dependency management

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/sampledistribution/
│   │       ├── SampleDistributionApplication.java  # Main Spring Boot class
│   │       ├── controller/
│   │       │   └── SampleController.java           # Web controllers
│   │       ├── service/
│   │       │   └── SampleDistributionService.java  # Business logic
│   │       ├── model/
│   │       │   ├── Group.java                      # Data models
│   │       │   └── ExperimentSession.java
│   │       └── gui/
│   │           └── DesktopApplication.java         # Desktop GUI
│   └── resources/
│       ├── static/css/
│       │   └── style.css                          # Stylesheets
│       ├── templates/
│       │   ├── base.html                          # Base template
│       │   └── index.html                         # Main interface
│       └── application.properties                 # Configuration
```

## Conversion Notes

This Java version maintains full feature parity with the original Python version:

- All sample distribution algorithms preserved
- Identical user interface and behavior
- Same export functionality
- Equivalent desktop GUI experience
- Session management and state handling

The conversion replaces:
- Flask → Spring Boot
- Jinja2 → Thymeleaf
- Tkinter → Swing
- Python functions → Java services
- Flask sessions → Spring sessions