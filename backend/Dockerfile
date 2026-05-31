FROM public.ecr.aws/docker/library/maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn package -DskipTests -B

FROM public.ecr.aws/docker/library/eclipse-temurin:17-jre-alpine
RUN addgroup -S appgroup && adduser -S -u 1001 appuser -G appgroup
WORKDIR /app
COPY --from=build /app/target/finalSupplementation-0.0.1-SNAPSHOT.jar app.jar
RUN chown appuser:appgroup app.jar
USER 1001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
