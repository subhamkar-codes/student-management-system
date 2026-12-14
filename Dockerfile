# Stage 1: Build the application
FROM eclipse-temurin:27-jdk AS build

WORKDIR /app

# Copy Maven Wrapper and project files
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY src/ src/

# Make Maven Wrapper executable and build
RUN chmod +x mvnw && ./mvnw -B -DskipTests package


# Stage 2: Run the application
FROM eclipse-temurin:27-jre

WORKDIR /app

# Copy the executable JAR from the build stage
COPY --from=build /app/target/StudentManagement-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java -jar app.jar --server.port=${PORT:-8080}"]