# usage: db.sh save|restore   (disposable stack wk-rc1 only)
set -e
D=wk-rc1-db-1; A=wk-rc1-app-1; [ "$1" = save ] && F=wikicook T=wikicook_ready || { F=wikicook_ready; T=wikicook; }
docker stop -t 10 $A >/dev/null
printf "DROP DATABASE IF EXISTS $T;\nCREATE DATABASE $T TEMPLATE $F;\n" | MSYS_NO_PATHCONV=1 docker exec -i $D sh -c 'psql -X -q -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d postgres'
docker start $A >/dev/null; for i in $(seq 1 90); do [ "$(docker inspect -f '{{.State.Health.Status}}' $A)" = healthy ] && echo "$1 ok" && exit 0; sleep 1; done; echo TIMEOUT; exit 1
