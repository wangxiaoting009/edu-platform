# ---------- Build ----------
FROM eclipse-temurin:26-jdk AS build

WORKDIR /workspace

COPY . .

RUN chmod +x mvnw && ./mvnw -B -DskipTests package

# ---------- Runtime ----------
FROM eclipse-temurin:26-jdk

WORKDIR /app

COPY --from=build /workspace/edu-admin/target/edu-admin-*.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]