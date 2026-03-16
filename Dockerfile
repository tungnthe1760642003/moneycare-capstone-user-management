# Runtime only - JAR được build sẵn từ local
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Add non-root user for security
RUN addgroup -S spring && adduser -S spring -G spring

# Copy JAR đã build từ local
COPY target/spring-boot-boilerplate.jar app.jar

# Change ownership
RUN chown -R spring:spring /app
USER spring

EXPOSE 9999

# JVM tuning for container
ENTRYPOINT ["java", \
    "-XX:+UseContainerSupport", \
    "-XX:MaxRAMPercentage=75.0", \
    "-XX:InitialRAMPercentage=50.0", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", "app.jar"]
