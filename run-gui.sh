#!/bin/bash
# Script to run the GUI Desktop application

echo "Starting Sample Distribution System - Desktop GUI Version"
echo "========================================================="

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "Java is not installed. Please install Java 21 or later."
    exit 1
fi

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "Maven is not installed. Please install Maven."
    exit 1
fi

echo "Building the application..."
mvn clean compile

if [ $? -eq 0 ]; then
    echo "Starting GUI Desktop application..."
    mvn exec:java -Dexec.mainClass="com.sampledistribution.gui.DesktopApplication"
else
    echo "Build failed. Please check the error messages above."
    exit 1
fi