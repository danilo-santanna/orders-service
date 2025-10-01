FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY . .
RUN ./gradlew clean bootJar || ./gradlew clean bootJar
CMD ["sh","-lc","java -jar build/libs/*.jar"]
