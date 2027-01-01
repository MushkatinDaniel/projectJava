# conditional-profile

Spring Boot приложение: реализация `SystemProfile` выбирается параметром `netology.profile.dev`.

Нужны Java 17+ и Maven (или IntelliJ IDEA).

## Запуск

    mvn spring-boot:run

Проверка: http://localhost:8080/profile

| netology.profile.dev | Ответ |
|---|---|
| true | Current profile is dev |
| false или не задан | Current profile is production |

Запуск в production без правки файла:

    mvn spring-boot:run -Dspring-boot.run.arguments=--netology.profile.dev=false
