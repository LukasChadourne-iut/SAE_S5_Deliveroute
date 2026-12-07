FROM maven:4.0.0-rc-7-eclipse-temurin-27 AS build
WORKDIR /API/deliveroute
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

#Distribution du fichier java
FROM eclipse-temurin:27-jre
WORKDIR /API/deliveroute
COPY --from=build /API/deliveroute/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]