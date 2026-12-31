#!/usr/bin/env bash
# Exercise the actual import script offline with a fake clock and token endpoint.
set -euo pipefail
cd "$(dirname "$0")/.."
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
sed -n '/^ *TOKEN_URL=/,/echo "Waiting for Workbench REST API/{ /echo "Waiting for Workbench REST API/d; p; }' \
  manifests/workbench-import-job.yaml > "$tmp/token.sh"
test -s "$tmp/token.sh"

KC_CLIENT_ID=test-client
KC_CLIENT_SECRET=private-test-secret
TOKEN_URL=https://example.invalid/token
DEBUG_REST=true
date() { cat "$tmp/time"; }
sleep() { echo "$(( $(date) + $1 ))" > "$tmp/time"; }
curl() {
  local code limit=15
  if (( 300 - $(date) < limit )); then limit=$((300 - $(date))); fi
  [[ " $* " == *" --connect-timeout 5 --max-time $limit "* ]] || return 99
  read -r code < "$tmp/replies" || return 99
  tail -n +2 "$tmp/replies" > "$tmp/rest"
  mv "$tmp/rest" "$tmp/replies"
  case "$code" in
    200) printf '{"access_token":"private-test-token"}\n200' ;;
    empty) printf '{"access_token":""}\n200' ;;
    malformed) printf 'private-test-body\n200' ;;
    [0-9][0-9][0-9]) printf '{"error_description":"private-test-body"}\n%s' "$code" ;;
    *) printf '\n000'; return "$code" ;;
  esac
}

check() {
  local expected=$1 elapsed=$2 result=0
  shift 2
  echo 0 > "$tmp/time"
  printf '%s\n' "$@" > "$tmp/replies"
  set +e
  (
    set -e
    source "$tmp/token.sh"
    test "$TOKEN" = private-test-token
  ) > "$tmp/output" 2>&1
  result=$?
  set -e
  if [[ $result != "$expected" || $(date) != "$elapsed" || -s "$tmp/replies" ]] ||
     grep -q 'private-test' "$tmp/output"; then
    echo "Unexpected token behavior for $* (exit $result, elapsed $(date)s)" >&2
    exit 1
  fi
}

check 0 0 200
check 0 20 7 7 7 502 200
check 0 25 6 28 408 429 503 200
for error in 400 401 403 404 60 empty malformed; do
  check 1 0 "$error"
done
check 1 295 $(printf '503 %.0s' {1..60})
grep -q 'budget exhausted' "$tmp/output"
echo "Workbench token tests passed"
