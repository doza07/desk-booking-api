FROM eclipse-temurin:21-jdk AS builder
WORKDIR /app
COPY . /app
RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:21-jre
RUN addgroup --system spring && adduser --system --ingroup spring spring
USER spring:spring
COPY --from=builder /app/target/desk-app.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app.jar"]