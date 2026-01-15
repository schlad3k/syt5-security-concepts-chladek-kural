#!/bin/bash

# Windpark Portal - Quick Start Script

echo "Windpark Portal - Starting Application"
echo "======================================"

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed. Please install Java 17 or higher."
    exit 1
fi

# Check if Gradle is installed
if ! command -v ./gradlew &> /dev/null && ! command -v gradle &> /dev/null; then
    echo "Error: Gradle is not installed. Please install Gradle 7+ or use the Gradle wrapper."
    echo "You can download the Gradle wrapper by running: gradle wrapper"
    exit 1
fi

# Use gradlew if available, otherwise use system gradle
if [ -f "./gradlew" ]; then
    GRADLE_CMD="./gradlew"
elif command -v gradle &> /dev/null; then
    GRADLE_CMD="gradle"
else
    echo "Error: No Gradle found. Please install Gradle or run 'gradle wrapper' first."
    exit 1
fi

# Build the project
echo "Building project..."
$GRADLE_CMD clean build -x test

if [ $? -ne 0 ]; then
    echo "Error: Build failed. Please check the errors above."
    exit 1
fi

# Run the application
echo "Starting application..."
echo "Application will be available at http://localhost:8081"
echo ""
echo "Note: Make sure to set environment variables for OAuth and/or LDAP configuration."
echo "See env.example for required variables."
echo ""

$GRADLE_CMD bootRun

