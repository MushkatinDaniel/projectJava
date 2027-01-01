# ELK + Spring Boot

## Что где лежит

| Файл | Назначение |
|---|---|
| `docker-compose.yml` | приложение и все сервисы ELK |
| `src/main/resources/logback-spring.xml` | `filebeatAppender`: запись JSON в файл |
| `filebeat/filebeat.yml` | читает файл и отправляет в Logstash |
| `logstash/pipeline/logstash.conf` | принимает и пишет в индекс `springboot-logs-ГГГГ.ММ.ДД` |
| `kibana/setup.sh` | создаёт шаблон индекса, data view и настройки Discover |
| `elasticsearch-data/` | данные Elasticsearch (появится после запуска) |

