FROM eclipse-temurin:17-jre

WORKDIR /app

# Copy the built JAR
COPY target/*.jar app.jar

# Expose port
EXPOSE 8080

# Set the entrypoint
ENTRYPOINT ["java", "-jar", "app.jar"]
