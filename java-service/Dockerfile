FROM eclipse-temurin:21-jdk AS build
WORKDIR /build
# 先在 java-service 目录执行 mvnw package，镜像只接收已验证的 JAR。
COPY target/enterprise-support-platform-0.0.1-SNAPSHOT.jar app.jar

FROM eclipse-temurin:21-jre
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && useradd --create-home --uid 10001 appuser
WORKDIR /app
COPY --from=build /build/app.jar app.jar
RUN chown -R appuser:appuser /app
USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
