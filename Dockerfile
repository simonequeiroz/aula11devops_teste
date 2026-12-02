# Etapa 1 - Construir a aplicação (o projeto Maven fica na pasta aula11devops)
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY aula11devops/pom.xml .
RUN mvn dependency:go-offline -B

COPY aula11devops/src ./src

# Os testes já rodam no GitHub Actions; aqui só empacotamos
RUN mvn clean package -DskipTests

# Etapa 2 - Executar a aplicação
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
