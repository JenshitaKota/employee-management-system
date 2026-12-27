# One image with the React app and the API together, so there is one address and one service.
FROM node:22-alpine AS web
WORKDIR /web
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
# Shows the demo logins on the sign-in page. They work only if the server gets the same
# value in EMS_DEMO_PASSWORD. This is public, so never use a real password here.
ARG VITE_DEMO_PASSWORD=""
RUN VITE_API_URL=/api VITE_DEMO_PASSWORD=$VITE_DEMO_PASSWORD npm run build

FROM maven:3.9-eclipse-temurin-21 AS api
WORKDIR /api
COPY backend/pom.xml ./
RUN mvn -B -q dependency:go-offline
COPY backend/src ./src
COPY --from=web /web/dist ./src/main/resources/static
RUN mvn -B -q package -DskipTests

FROM eclipse-temurin:21-jre-alpine
RUN adduser -D app
USER app
COPY --from=api /api/target/employee-management-system-*.jar /app.jar
ENV SPRING_PROFILES_ACTIVE=prod JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70 -XX:+UseSerialGC"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
