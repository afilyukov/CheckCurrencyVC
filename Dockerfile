# Официальный образ Eclipse Temurin с Docker Hub, библиотека library/eclipse-temurin.
# Сборка 25.0.5.1+2, JRE, Ubuntu 24.04 (noble). Только Linux.
# Дайджест — индекс манифеста тега 25.0.5.1_2-jre-noble на 2026-11-20.
# Плавающий тег 25-jre не использовать: он общий с Windows и с другой сборкой Ubuntu.
FROM eclipse-temurin:25.0.5.1_2-jre-noble@sha256:2ec98aa522c472deadfd2b7c5b39bca680e33ef522a53a72f10789bdf89a6bb5
ARG JAR_FILE=CheckCurrencyVC-1.0.0.jar
COPY ${JAR_FILE} /app/app.jar
WORKDIR /app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
