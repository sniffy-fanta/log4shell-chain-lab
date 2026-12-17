#!/bin/bash
# Run against a disposable local Compose project only.
set -euo pipefail
tmp=$(mktemp -d)
trap 'rm -f "$tmp"/{cookies,body,headers,test.txt}; rmdir "$tmp"' EXIT
base=http://127.0.0.1:9000
user="test_$(date +%s)"
pass=$(openssl rand -hex 12)
request() {
  local path=$1
  shift
  curl -fsS -c "$tmp/cookies" -b "$tmp/cookies" -D "$tmp/headers" -o "$tmp/body" "$base$path" "$@"
}
request /
request /signup -d "username=$user&password=$pass&passwordConfirm=$pass&email=$user@example.invalid&address=demo"
grep -qi 'location: .*login' "$tmp/headers"
request /login -d "username=$user&password=$pass"
request /board
grep -q '게시판 이용 안내' "$tmp/body"
echo "PASS signup, login, seed"
echo "sample-$user" > "$tmp/test.txt"
request /board/write -F "title=$user" -F "content=sample" -F "file=@$tmp/test.txt"
id=$(sed -nE 's|^[Ll]ocation: .*/board/([0-9]+).*|\1|p' "$tmp/headers")
test -n "$id"
request "/board/$id"
grep -q "$user" "$tmp/body"
request "/board/$id/download"
cmp "$tmp/test.txt" "$tmp/body"
echo "PASS create, read, attachment"
request "/board/$id/edit" -F "title=updated-$user" -F "content=changed"
request "/board/$id"
grep -q "updated-$user" "$tmp/body"
request "/board/$id/delete" -d ''
request /board
! grep -q "updated-$user" "$tmp/body" || exit 1
echo "PASS edit, delete"
request /mypage/leave -d ''
grep -qi 'location: .*/' "$tmp/headers"
