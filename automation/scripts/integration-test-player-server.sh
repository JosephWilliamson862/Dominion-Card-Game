#!/usr/bin/env bash
# Smoke test: start the Spring Boot player server JAR, wait until POST /decide with {} returns 400,
# then POST a valid /decide body and assert 200 + JSON .decision.
#
# Regenerate automation/scripts/fixtures/decide-minimal.json from automation/:
#   mvn -f server/pom.xml test-compile exec:java \
#     -Dexec.mainClass=edu.brandeis.cosi103a.groupk.server.GenerateDecideMinimalFixture \
#     -Dexec.classpathScope=test -Dexec.args=scripts/fixtures/decide-minimal.json

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
AUTOMATION_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
FIXTURE="${SCRIPT_DIR}/fixtures/decide-minimal.json"

pick_port() {
  python3 -c "import socket; s=socket.socket(); s.bind(('',0)); print(s.getsockname()[1]); s.close()"
}

find_jar() {
  # shellcheck disable=SC2012
  ls "${AUTOMATION_DIR}"/server/target/server-*.jar 2>/dev/null | head -1 || true
}

JAR="$(find_jar)"
if [[ -z "${JAR}" || ! -f "${JAR}" ]]; then
  echo "Server JAR not found; building (mvn -pl server -am package -DskipTests)..." >&2
  (cd "${AUTOMATION_DIR}" && mvn -pl server -am package -DskipTests -q)
  JAR="$(find_jar)"
fi
if [[ -z "${JAR}" || ! -f "${JAR}" ]]; then
  echo "error: could not find server JAR under ${AUTOMATION_DIR}/server/target/" >&2
  exit 1
fi

if [[ ! -f "${FIXTURE}" ]]; then
  echo "error: missing fixture ${FIXTURE}" >&2
  exit 1
fi

SERVER_PORT="$(pick_port)"
export SERVER_PORT

java -jar "${JAR}" --server.port="${SERVER_PORT}" &
SERVER_PID=$!

cleanup() {
  if kill -0 "${SERVER_PID}" 2>/dev/null; then
    kill "${SERVER_PID}" 2>/dev/null || true
    wait "${SERVER_PID}" 2>/dev/null || true
  fi
}
trap cleanup EXIT INT TERM

BASE_URL="http://127.0.0.1:${SERVER_PORT}"
READY_TIMEOUT_SEC=60
READY_INTERVAL=0.5
ready=false
for ((i = 0; i < READY_TIMEOUT_SEC * 2; i++)); do
  code="$(curl -sS -o /dev/null -w '%{http_code}' \
    -X POST "${BASE_URL}/decide" \
    -H "Content-Type: application/json" \
    -d '{}' 2>/dev/null || echo "000")"
  if [[ "${code}" == "400" ]]; then
    ready=true
    break
  fi
  sleep "${READY_INTERVAL}"
done

if [[ "${ready}" != "true" ]]; then
  echo "error: server did not become ready (expected POST /decide with {} -> 400) within ${READY_TIMEOUT_SEC}s" >&2
  exit 1
fi

tmp="$(mktemp)"
http_code="$(curl -sS -o "${tmp}" -w '%{http_code}' \
  -X POST "${BASE_URL}/decide" \
  -H "Content-Type: application/json" \
  --data-binary "@${FIXTURE}")"
body="$(cat "${tmp}")"
rm -f "${tmp}"

if [[ "${http_code}" != "200" ]]; then
  echo "error: POST /decide with fixture expected 200, got ${http_code}; body: ${body}" >&2
  exit 1
fi

if ! echo "${body}" | jq -e '.decision' >/dev/null 2>&1; then
  echo "error: response JSON missing .decision: ${body}" >&2
  exit 1
fi

echo "integration smoke test OK (${BASE_URL}/decide -> 200, .decision present)"
