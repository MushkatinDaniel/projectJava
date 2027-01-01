# Мониторинг памяти: Spring Boot + Prometheus + Grafana

## Запуск

```bash
docker compose up --build
```



| Что | Адрес |
|---|---|
| Метрики приложения | http://localhost:8080/actuator/prometheus |
| Prometheus: цели | http://localhost:9090/targets |
| Prometheus: алерты | http://localhost:9090/alerts |
| Grafana (дашборд открыт на главной, вход не нужен) | http://localhost:3000 |

Логин администратора Grafana: `admin` / `admin` 