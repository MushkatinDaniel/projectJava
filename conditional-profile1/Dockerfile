FROM eclipse-temurin:17-jre
EXPOSE 8080
ADD target/conditional-profile-0.0.1-SNAPSHOT.jar myapp.jar
ENTRYPOINT ["java","-jar","/myapp.jar"]
