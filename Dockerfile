# Ustam Nerede backend - bulut dağıtımı (Railway, Render vb.)
# Gerekli ortam değişkenleri: DB_URL, DB_USERNAME, DB_PASSWORD, JWT_SECRET (en az 32 karakter)
# İsteğe bağlı: ADMIN_EMAIL, ADMIN_PASSWORD (ilk yönetici hesabı)

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -Duser.timezone=Europe/Istanbul"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
