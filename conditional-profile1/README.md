# conditional-profile

Spring Boot приложение: реализация `SystemProfile` выбирается параметром `netology.profile.dev`.

Нужны Java 17+ и Maven (или IntelliJ IDEA).

## Запуск

    mvn spring-boot:run

Проверка: http://localhost:8080/profile (порт задаётся server.port)

| netology.profile.dev | Ответ |
|---|---|
| true | Current profile is dev |
| false или не задан | Current profile is production |

Запуск в production без правки файла:

    mvn spring-boot:run -Dspring-boot.run.arguments=--netology.profile.dev=false

## Docker и интеграционные тесты


1. В application.properties: server.port=8080, netology.profile.dev=true. В Dockerfile: EXPOSE 8080.

       mvn clean package -DskipTests
       docker build -t devapp .

2. В application.properties: server.port=8081, netology.profile.dev=false. В Dockerfile: EXPOSE 8081.

       mvn clean package -DskipTests
       docker build -t prodapp .

3. Запуск тестов:

       mvn test
