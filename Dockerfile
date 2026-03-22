# Step 1: Use a Java 21 image
FROM eclipse-temurin:21-jdk-alpine

# Step 2: Set the working directory
WORKDIR /app

# Step 3: Copy your built JAR file into the container
# (Make sure you run 'mvn clean package' first!)
COPY target/*.jar app.jar

# Step 4: Run the app
ENTRYPOINT ["java", "-jar", "app.jar"]