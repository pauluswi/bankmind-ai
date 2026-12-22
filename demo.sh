#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
RUN_DIR="$ROOT_DIR/.demo"
BACKEND_PID_FILE="$RUN_DIR/backend.pid"
FRONTEND_PID_FILE="$RUN_DIR/frontend.pid"
BACKEND_LOG="$RUN_DIR/backend.log"
FRONTEND_LOG="$RUN_DIR/frontend.log"
FRONTEND_COMMAND="ng serve --host 127.0.0.1 --port 4200"
BACKEND_URL="http://127.0.0.1:8081"
FRONTEND_URL="http://127.0.0.1:4200"
STARTUP_TIMEOUT="${DEMO_STARTUP_TIMEOUT:-180}"

mkdir -p "$RUN_DIR"

http_status() {
  curl --connect-timeout 1 --max-time 2 --silent --output /dev/null \
    --write-out '%{http_code}' "$1" 2>/dev/null || true
}

backend_ready() {
  [[ "$(http_status "$BACKEND_URL/api/v1/documents")" == "401" ]]
}

frontend_ready() {
  [[ "$(http_status "$FRONTEND_URL")" == "200" ]]
}

port_is_listening() {
  command -v lsof >/dev/null 2>&1 &&
    lsof -nP -iTCP:"$1" -sTCP:LISTEN >/dev/null 2>&1
}

owned_process_running() {
  local pid_file="$1"
  local expected_command="$2"
  local pid command

  [[ -f "$pid_file" ]] || return 1
  pid="$(cat "$pid_file")"
  if [[ ! "$pid" =~ ^[0-9]+$ ]] || ! kill -0 "$pid" 2>/dev/null; then
    rm -f "$pid_file"
    return 1
  fi

  command="$(ps -p "$pid" -o command= 2>/dev/null || true)"
  if [[ "$command" != *"$expected_command"* ]]; then
    printf 'Ignoring stale %s PID file; process %s is not the demo service.\n' \
      "$(basename "$pid_file" .pid)" "$pid" >&2
    rm -f "$pid_file"
    return 1
  fi
  return 0
}

wait_for_service() {
  local name="$1"
  local ready_function="$2"
  local pid_file="$3"
  local i

  for ((i = 0; i < STARTUP_TIMEOUT; i++)); do
    if "$ready_function"; then
      printf '%s is ready.\n' "$name"
      return 0
    fi
    if [[ -f "$pid_file" ]] && ! kill -0 "$(cat "$pid_file")" 2>/dev/null; then
      break
    fi
    sleep 1
  done

  printf '%s did not become ready. Recent log output:\n' "$name" >&2
  if [[ "$name" == "Backend" ]]; then
    tail -n 40 "$BACKEND_LOG" >&2 || true
  else
    tail -n 40 "$FRONTEND_LOG" >&2 || true
  fi
  return 1
}

start_backend() {
  if backend_ready; then
    if owned_process_running "$BACKEND_PID_FILE" "bankmind-ai-0.0.1-SNAPSHOT.jar"; then
      printf 'Backend is already running under demo.sh.\n'
    else
      printf 'Backend is already responding at %s (started elsewhere).\n' "$BACKEND_URL"
    fi
    return 0
  fi
  if owned_process_running "$BACKEND_PID_FILE" "bankmind-ai-0.0.1-SNAPSHOT.jar"; then
    printf 'Backend is already starting under demo.sh.\n'
    wait_for_service "Backend" backend_ready "$BACKEND_PID_FILE"
    return
  fi
  if port_is_listening 8081; then
    printf 'Port 8081 is occupied by another process; leaving it untouched.\n' >&2
    return 1
  fi
  if ! command -v java >/dev/null 2>&1; then
    printf 'Java 21 or newer is required to run the backend.\n' >&2
    return 1
  fi

  printf 'Building backend (first run may download Maven dependencies)...\n'
  (
    cd "$ROOT_DIR/backend"
    ./mvnw -q -DskipTests package
  )

  local jar="$ROOT_DIR/backend/target/bankmind-ai-0.0.1-SNAPSHOT.jar"
  if [[ ! -f "$jar" ]]; then
    printf 'Backend build did not produce the expected executable JAR: %s\n' "$jar" >&2
    return 1
  fi

  nohup java -jar "$jar" >"$BACKEND_LOG" 2>&1 </dev/null &
  printf '%s\n' "$!" >"$BACKEND_PID_FILE"
  wait_for_service "Backend" backend_ready "$BACKEND_PID_FILE"
}

start_frontend() {
  if frontend_ready; then
    if owned_process_running "$FRONTEND_PID_FILE" "$FRONTEND_COMMAND"; then
      printf 'Frontend is already running under demo.sh.\n'
    else
      printf 'Frontend is already responding at %s (started elsewhere).\n' "$FRONTEND_URL"
    fi
    return 0
  fi
  if owned_process_running "$FRONTEND_PID_FILE" "$FRONTEND_COMMAND"; then
    printf 'Frontend is already starting under demo.sh.\n'
    wait_for_service "Frontend" frontend_ready "$FRONTEND_PID_FILE"
    return
  fi
  if port_is_listening 4200; then
    printf 'Port 4200 is occupied by another process; leaving it untouched.\n' >&2
    return 1
  fi
  if ! command -v node >/dev/null 2>&1 || ! command -v npm >/dev/null 2>&1; then
    printf 'Node.js 20 or newer and npm are required to run the frontend.\n' >&2
    return 1
  fi

  if [[ ! -x "$ROOT_DIR/frontend/node_modules/.bin/ng" ]]; then
    printf 'Installing frontend dependencies with npm ci...\n'
    (cd "$ROOT_DIR/frontend" && npm ci)
  fi

  nohup "$ROOT_DIR/frontend/node_modules/.bin/ng" serve \
    --host 127.0.0.1 --port 4200 >"$FRONTEND_LOG" 2>&1 </dev/null &
  printf '%s\n' "$!" >"$FRONTEND_PID_FILE"
  wait_for_service "Frontend" frontend_ready "$FRONTEND_PID_FILE"
}

stop_service() {
  local name="$1"
  local pid_file="$2"
  local expected_command="$3"
  local pid i

  if ! owned_process_running "$pid_file" "$expected_command"; then
    printf '%s is not managed by demo.sh; leaving any external process untouched.\n' "$name"
    return 0
  fi

  pid="$(cat "$pid_file")"
  kill "$pid"
  for ((i = 0; i < 10; i++)); do
    if ! kill -0 "$pid" 2>/dev/null; then
      rm -f "$pid_file"
      printf '%s stopped.\n' "$name"
      return 0
    fi
    sleep 1
  done

  printf '%s (PID %s) did not stop; inspect it before taking further action.\n' "$name" "$pid" >&2
  return 1
}

show_status() {
  if backend_ready; then
    printf 'Backend:  ready at %s\n' "$BACKEND_URL"
  else
    printf 'Backend:  not responding at %s\n' "$BACKEND_URL"
  fi
  if frontend_ready; then
    printf 'Frontend: ready at %s\n' "$FRONTEND_URL"
  else
    printf 'Frontend: not responding at %s\n' "$FRONTEND_URL"
  fi
}

show_logs() {
  local logs=()
  [[ -f "$BACKEND_LOG" ]] && logs+=("$BACKEND_LOG")
  [[ -f "$FRONTEND_LOG" ]] && logs+=("$FRONTEND_LOG")
  if ((${#logs[@]} == 0)); then
    printf 'No demo logs yet. Run ./demo.sh start first.\n'
    return 0
  fi
  tail -n 40 -f "${logs[@]}"
}

usage() {
  cat <<'EOF'
Usage: ./demo.sh [start|stop|restart|status|logs]

  start    Build and start the backend and frontend
  stop     Stop only services started by this script
  restart  Stop managed services, then start them again
  status   Show whether the demo URLs respond
  logs     Follow demo logs
EOF
}

command="${1:-start}"
case "$command" in
  start)
    start_backend
    start_frontend
    printf '\nDemo is ready:\n  Employee portal: %s\n  Backend API:     %s\n' \
      "http://localhost:4200" "$BACKEND_URL"
    ;;
  stop)
    result=0
    stop_service "Backend" "$BACKEND_PID_FILE" "bankmind-ai-0.0.1-SNAPSHOT.jar" || result=1
    stop_service "Frontend" "$FRONTEND_PID_FILE" "$FRONTEND_COMMAND" || result=1
    exit "$result"
    ;;
  restart)
    "$0" stop
    "$0" start
    ;;
  status)
    show_status
    ;;
  logs)
    show_logs
    ;;
  help|-h|--help)
    usage
    ;;
  *)
    usage >&2
    exit 2
    ;;
esac
