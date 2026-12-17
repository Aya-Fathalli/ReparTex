# =============================================================
# ReparTex — Image du backend Spring Boot
# Étape 1 : compilation avec Maven   |   Étape 2 : exécution légère (JRE)
# =============================================================

# ---------- Étape 1 : build ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# Télécharge d'abord les dépendances (mises en cache tant que pom.xml ne change pas)
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Compile l'application (les tests sont lancés par la CI GitHub)
COPY src ./src
RUN mvn -B -q -DskipTests package

# ---------- Étape 2 : exécution ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/target/repartex-backend-*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
