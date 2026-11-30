FROM eclipse-temurin:27-alpine-3.24

# Create log directory
RUN mkdir -p /var/log/app && chmod 777 /var/log/app

WORKDIR /app

COPY target/*.jar app.jar

ENV APP_NAME=spring-boot-app
ENV ENVIRONMENT=production

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]