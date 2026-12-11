FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -ntp clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN groupadd --system app && useradd --system --gid app --home-dir /app app
COPY --from=build --chown=app:app /workspace/target/JtSpringProject-0.0.1-SNAPSHOT.war /app/app.war
USER app
ENV PORT=8080
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.war"]
