#!/bin/bash
set -eu
generate() {
  if [ ! -s "$1" ]; then
    [ ! -d /var/lib/mysql/mysql ] || { echo "Missing credential volume: $1" >&2; exit 1; }
    od -An -N "$2" -tx1 /dev/urandom | tr -d ' \n' > "$1"
  fi
  chown mysql:mysql "$1"
  chmod "$3" "$1"
}
generate /var/lib/local/root 24 400
generate /var/lib/local/operator 16 400
generate /local/api/password 24 444
generate /local/admin/password 24 444
generate /local/admin/key 8 444
exec docker-entrypoint.sh mysqld
