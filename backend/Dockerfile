FROM gradle:8.14.2-jdk21 AS build
WORKDIR /workspace
COPY gradle ./gradle
COPY backend ./backend
RUN printf 'pluginManagement { repositories { gradlePluginPortal(); mavenCentral() } }\ndependencyResolutionManagement { repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS); repositories { mavenCentral() } }\nrootProject.name = "ChatBotBackend"\ninclude(":backend")\n' > settings.gradle.kts
RUN gradle :backend:bootJar --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/backend/build/libs/*.jar /app/chatbot-backend.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/chatbot-backend.jar"]
