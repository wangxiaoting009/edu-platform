# ---------- Build ----------
FROM eclipse-temurin:26-jdk AS build

WORKDIR /workspace

COPY . .

RUN --mount=type=cache,target=/root/.m2 \
    chmod +x mvnw && \
    attempt=0; until ./mvnw -B -DskipTests package; do \
        attempt=$((attempt + 1)); \
        if [ "$attempt" -ge 5 ]; then exit 1; fi; \
        echo "Maven 下载失败，10 秒后重试（第 $attempt 次）"; \
        sleep 10; \
    done

# ---------- Runtime ----------
FROM eclipse-temurin:26-jdk

WORKDIR /app

COPY --from=build /workspace/edu-admin/target/edu-admin-*.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]