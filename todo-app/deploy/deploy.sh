#!/usr/bin/env bash

set -euo pipefail

IMAGE="${1:?не указан образ}"
VERSION="${2:?не указана версия}"
APP_PORT="${APP_PORT:-8080}"
BASE_DIR="${BASE_DIR:-$HOME/todo}"
CONF="$BASE_DIR/nginx/default.conf"

mkdir -p "$BASE_DIR/nginx"
docker network inspect todo >/dev/null 2>&1 || docker network create todo

# Какой цвет сейчас обслуживает трафик
if grep -q 'todo-blue' "$CONF" 2>/dev/null; then
  OLD=blue; NEW=green
else
  OLD=green; NEW=blue
fi
echo "Новая версия запускается в контейнере todo-$NEW"

docker pull "$IMAGE"
docker rm -f "todo-$NEW" >/dev/null 2>&1 || true
docker run -d --name "todo-$NEW" --network todo --restart unless-stopped \
  -e APP_VERSION="$VERSION" "$IMAGE"


status=starting
for _ in $(seq 1 45); do
  status=$(docker inspect -f '{{.State.Health.Status}}' "todo-$NEW")
  [ "$status" = healthy ] && break
  sleep 2
done
if [ "$status" != healthy ]; then
  echo "todo-$NEW не прошёл проверку здоровья, старая версия продолжает работать" >&2
  docker logs --tail 100 "todo-$NEW" >&2
  docker rm -f "todo-$NEW"
  exit 1
fi


[ -f "$CONF" ] && cp "$CONF" "$CONF.bak"
cat > "$CONF" <<NGINX
server {
    listen 80;
    location / {
        proxy_pass http://todo-$NEW:8080;
        proxy_set_header Host \$host;
        proxy_set_header X-Real-IP \$remote_addr;
    }
}
NGINX

rollback() {
  echo "Переключение не удалось, откат" >&2
  if [ -f "$CONF.bak" ]; then
    mv "$CONF.bak" "$CONF"
    docker exec todo-proxy nginx -s reload || true
  else
    rm -f "$CONF"
  fi
  docker rm -f "todo-$NEW" || true
  exit 1
}

if docker inspect todo-proxy >/dev/null 2>&1; then
  docker start todo-proxy >/dev/null || rollback
  docker exec todo-proxy nginx -t || rollback
  docker exec todo-proxy nginx -s reload || rollback
else
  docker run -d --name todo-proxy --network todo --restart unless-stopped \
    -p "$APP_PORT:80" -v "$BASE_DIR/nginx:/etc/nginx/conf.d:ro" nginx:stable-alpine \
    || { docker rm -f todo-proxy >/dev/null 2>&1 || true; rollback; }
fi


ok=false
for _ in $(seq 1 15); do
  if curl -fsS "http://127.0.0.1:$APP_PORT/actuator/info" 2>/dev/null | grep -qF "$VERSION"; then
    ok=true; break
  fi
  sleep 2
done
[ "$ok" = true ] || rollback


sleep 5
docker stop "todo-$OLD" >/dev/null 2>&1 || true
docker rm "todo-$OLD" >/dev/null 2>&1 || true
rm -f "$CONF.bak"
docker image prune -f >/dev/null
echo "Готово: активен todo-$NEW, версия $VERSION"
