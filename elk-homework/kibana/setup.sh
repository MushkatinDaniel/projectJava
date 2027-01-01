#!/bin/bash
set -euo pipefail

ES=http://elasticsearch:9200
KIBANA=http://kibana:5601

# request METHOD URL JSON
request() {
  curl --fail-with-body -sS -X "$1" "$2" \
    -H 'Content-Type: application/json' -H 'kbn-xsrf: true' -d "$3"
  echo
}

echo "1. Шаблон индекса: типы полей"
request PUT "$ES/_index_template/springboot-logs" '{
  "index_patterns": ["springboot-logs-*"],
  "priority": 200,
  "template": {
    "settings": { "number_of_shards": 1, "number_of_replicas": 0 },
    "mappings": {
      "properties": {
        "@timestamp":  { "type": "date" },
        "level":       { "type": "keyword" },
        "logger_name": { "type": "keyword" },
        "thread_name": { "type": "keyword" },
        "orderId":     { "type": "keyword" },
        "message":     { "type": "text" },
        "stack_trace": { "type": "text" }
      }
    }
  }
}'

echo "2. Data view (index pattern)"
request POST "$KIBANA/api/data_views/data_view" '{
  "override": true,
  "data_view": {
    "id": "springboot-logs",
    "name": "Spring Boot logs",
    "title": "springboot-logs-*",
    "timeFieldName": "@timestamp",
    "allowNoIndex": true
  }
}'

echo "3. Data view по умолчанию"
request POST "$KIBANA/api/data_views/default" '{ "data_view_id": "springboot-logs", "force": true }'

echo "4. Настройки Discover: колонки, сортировка, период, автообновление"
request POST "$KIBANA/api/kibana/settings" '{
  "changes": {
    "defaultColumns": ["level", "logger_name", "message"],
    "discover:sort:defaultOrder": "desc",
    "timepicker:timeDefaults": "{\"from\":\"now-1y\",\"to\":\"now\"}",
    "timepicker:refreshIntervalDefaults": "{\"pause\":false,\"value\":5000}"
  }
}'

echo "Настройка завершена"
