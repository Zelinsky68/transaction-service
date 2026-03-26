# Этап сборки (build)
FROM maven:3.8.4-eclipse-temurin-17 AS build
WORKDIR /app

# Копируем файлы зависимостей
COPY pom.xml .
COPY src ./src

# Собираем приложение
RUN mvn clean package -DskipTests

# Этап выполнения (runtime)
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Копируем собранный jar файл
COPY --from=build /app/target/*.jar app.jar

# Открываем порт
EXPOSE 8083

# Запускаем приложение
ENTRYPOINT ["java", "-jar", "app.jar"]
