FROM node:20-alpine AS frontend-build
WORKDIR /frontend

COPY from-fridge-front/package*.json ./
RUN npm ci

COPY from-fridge-front/ .
RUN npm run build


FROM maven:3.9-eclipse-temurin-21 AS backend-build
WORKDIR /app

COPY from-fridge-back/pom.xml .
COPY from-fridge-back/src ./src

COPY --from=frontend-build /frontend/dist ./src/main/resources/static

RUN mvn -DskipTests package


FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=backend-build /app/target/*.jar app.jar

ENV PORT=8080
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT} -jar app.jar"]