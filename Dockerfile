FROM eclipse-temurin:21-jre

RUN useradd --system --create-home --uid 10001 appuser

COPY target/*.jar app.jar

USER appuser

EXPOSE 8080

ENTRYPOINT ["java","-jar","app.jar"]