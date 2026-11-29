# Etapa 1: compila o projeto com Maven e gera o .jar
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q package -DskipTests

# Etapa 2: imagem final, só com o Java e o .jar (menor e mais rápida de subir)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/mynd-api-1.0.0.jar app.jar
EXPOSE 8080
# -Xmx limita a memória: o plano grátis do Render tem 512 MB.
ENTRYPOINT ["java", "-Xmx350m", "-jar", "app.jar"]
