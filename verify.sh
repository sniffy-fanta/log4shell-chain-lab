#!/bin/bash
set -euo pipefail
docker compose exec -T db cat /var/lib/local/operator |
  docker compose exec -T admin-web curl -fsS -d username=local_admin --data-urlencode password@- http://localhost:18080/admin/login |
  grep '관리자 대시보드' >/dev/null
echo "PASS admin login"
docker compose exec -T public-web curl -fsS http://public-data-api:8081/api/posts >/dev/null
if docker compose exec -T public-web getent hosts db; then exit 1; fi
for svc in db admin-web public-data-api; do
  test "$(docker inspect --format '{{len .HostConfig.PortBindings}}' "$(docker compose ps -q "$svc")")" = 0
done
echo "PASS network boundaries"
bash smoke.sh
