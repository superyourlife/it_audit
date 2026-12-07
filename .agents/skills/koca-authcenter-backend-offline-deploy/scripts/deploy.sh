#!/usr/bin/env bash
# KOCA AuthCenter offline build + deploy with per-stage timing.
# Runs on the operator machine and orchestrates build/deploy hosts over SSH.
set -euo pipefail

BUILD_HOST="${BUILD_HOST:-root@192.168.60.71}"
DEPLOY_HOST="${DEPLOY_HOST:-tsgz@192.168.72.113}"
REPO_DIR="${REPO_DIR:-/home/jzjk/tsgz/kicdgp_server_deploy}"
MODULE_DIR="${MODULE_DIR:-${REPO_DIR}/webapi/koca-authcenter}"
MAVEN_HOME="${MAVEN_HOME:-/home/jzjk/tsgz/tools/apache-maven-3.9.9}"
MAVEN_SETTINGS="${MAVEN_SETTINGS:-/home/jzjk/tsgz/.m2/settings.xml}"
GIT_USER="${GIT_USER:-}"
GIT_PASS="${GIT_PASS:-}"
GIT_BRANCH="${GIT_BRANCH:-master}"
REMOTE_DIR="${REMOTE_DIR:-/home/tsgz/moudle/koca-authcenter}"
JAR_NAME="${JAR_NAME:-koca-authcenter-7.0.1.jar}"
BACKUP_KEEP="${BACKUP_KEEP:-5}"
HTTP_PORT="${HTTP_PORT:-8091}"
HEALTH_PATH="${HEALTH_PATH:-/management/health}"
STARTUP_TIMEOUT="${STARTUP_TIMEOUT:-180}"

DO_PULL=1
DO_BUILD=1
DO_DEPLOY=1
ASSUME_YES=0

SSH_OPTS=(-o BatchMode=yes -o ConnectTimeout=10)

usage() {
  cat <<'EOF'
用法: bash scripts/deploy.sh [选项]

  --skip-pull      跳过 git pull，直接用构建机当前代码
  --skip-build     跳过 Maven 构建，复用 target 下已有 jar
  --skip-deploy    只拉代码 + 构建 + 校验产物，不传输/替换/重启
  -y, --yes        跳过替换 jar 前的确认
  -h, --help       显示帮助

环境变量（默认值）:
  BUILD_HOST=root@192.168.60.71
  DEPLOY_HOST=tsgz@192.168.72.113
  REPO_DIR=/home/jzjk/tsgz/kicdgp_server_deploy
  MODULE_DIR=$REPO_DIR/webapi/koca-authcenter
  MAVEN_HOME=/home/jzjk/tsgz/tools/apache-maven-3.9.9
  MAVEN_SETTINGS=/home/jzjk/tsgz/.m2/settings.xml
  GIT_USER=（可选，HTTP Git 账号）
  GIT_PASS=（可选，HTTP Git 密码）
  GIT_BRANCH=master
  REMOTE_DIR=/home/tsgz/moudle/koca-authcenter
  JAR_NAME=koca-authcenter-7.0.1.jar
  BACKUP_KEEP=5
  HTTP_PORT=8091
  HEALTH_PATH=/management/health
  STARTUP_TIMEOUT=180
EOF
}

while [ $# -gt 0 ]; do
  case "$1" in
    --skip-pull) DO_PULL=0 ;;
    --skip-build) DO_BUILD=0 ;;
    --skip-deploy) DO_DEPLOY=0 ;;
    -y|--yes) ASSUME_YES=1 ;;
    -h|--help) usage; exit 0 ;;
    *) echo "未知参数: $1" >&2; usage; exit 2 ;;
  esac
  shift
done

if { [ -n "$GIT_USER" ] && [ -z "$GIT_PASS" ]; } || { [ -z "$GIT_USER" ] && [ -n "$GIT_PASS" ]; }; then
  echo "GIT_USER 和 GIT_PASS 必须同时设置，或同时留空" >&2
  exit 2
fi

now() { python3 -c 'import time;print(f"{time.time():.3f}")'; }
elapsed() { awk -v a="$1" -v b="$2" 'BEGIN{printf "%.1f", b-a}'; }

pad() {
  python3 - "$1" "$2" <<'PYEOF'
import sys, unicodedata
s, w = sys.argv[1], int(sys.argv[2])
width = sum(2 if unicodedata.east_asian_width(c) in ("W", "F") else 1 for c in s)
sys.stdout.write(s + " " * max(0, w - width))
PYEOF
}

STAGE_NAMES=()
STAGE_SECS=()
TOTAL_START=$(now)
CURRENT_STAGE="初始化"

remote_exec() {
  local cmd="$1"
  local quoted
  quoted=$(printf '%q' "$cmd")
  ssh "${SSH_OPTS[@]}" "$BUILD_HOST" \
    "ssh -o BatchMode=yes -o ConnectTimeout=10 '$DEPLOY_HOST' $quoted"
}

stage() {
  local name="$1"; shift
  local t0 t1 secs
  CURRENT_STAGE="$name"
  t0=$(now)
  printf '\n── %s ─────────────────────────────────\n' "$name"
  "$@" </dev/null
  t1=$(now)
  secs=$(elapsed "$t0" "$t1")
  STAGE_NAMES+=("$name")
  STAGE_SECS+=("$secs")
  printf '✔ %s 完成：%ss\n' "$name" "$secs"
}

on_error() {
  local code=$?
  printf '\n✘ %s 失败（退出码 %s）\n' "$CURRENT_STAGE" "$code" >&2
  exit "$code"
}
trap on_error ERR

preflight() {
  ssh "${SSH_OPTS[@]}" "$BUILD_HOST" "true"
  if [ "$DO_DEPLOY" -eq 1 ]; then
    remote_exec "true"
    echo "SSH 链路正常: 操作机 -> ${BUILD_HOST} -> ${DEPLOY_HOST}"
  else
    echo "构建机 SSH 链路正常；--skip-deploy 模式不检查部署机"
  fi
}

pull_code() {
  ssh "${SSH_OPTS[@]}" "$BUILD_HOST" "set -e
cd '${REPO_DIR}'
echo \"分支: \$(git rev-parse --abbrev-ref HEAD)  远端: \$(git remote get-url origin)\"
if [ -n '${GIT_USER}' ]; then
  GIT_USER='${GIT_USER}' GIT_PASS='${GIT_PASS}' git \\
    -c credential.helper= \\
    -c 'credential.helper=!f() { echo username=\$GIT_USER; echo password=\$GIT_PASS; }; f' \\
    pull --ff-only origin '${GIT_BRANCH}'
else
  git pull --ff-only origin '${GIT_BRANCH}'
fi
echo \"当前提交: \$(git log --oneline -1)\""
}

build_offline() {
  ssh "${SSH_OPTS[@]}" "$BUILD_HOST" "set -e
export PATH=${MAVEN_HOME}/bin:\$PATH
cd '${MODULE_DIR}'
echo \"Maven: \$(mvn -v 2>/dev/null | head -1)\"
echo \"模块: ${MODULE_DIR}\"
echo \"settings: ${MAVEN_SETTINGS}\"
mvn -o -B -s '${MAVEN_SETTINGS}' clean package -DskipTests
ls -lh 'target/${JAR_NAME}'"
}

check_jar() {
  ssh "${SSH_OPTS[@]}" "$BUILD_HOST" "set -e
cd '${MODULE_DIR}'
test -f 'target/${JAR_NAME}' || { echo 'target 下没有 ${JAR_NAME}，需要先构建' >&2; exit 1; }
ls -lh 'target/${JAR_NAME}'
sha256sum 'target/${JAR_NAME}' | cut -d' ' -f1"
}

transfer_jar() {
  local src_sum dst_sum
  ssh "${SSH_OPTS[@]}" "$BUILD_HOST" \
    "scp -q -o BatchMode=yes -o ConnectTimeout=10 '${MODULE_DIR}/target/${JAR_NAME}' '${DEPLOY_HOST}:${REMOTE_DIR}/.${JAR_NAME}.new'"
  src_sum=$(ssh "${SSH_OPTS[@]}" "$BUILD_HOST" "sha256sum '${MODULE_DIR}/target/${JAR_NAME}' | cut -d' ' -f1")
  dst_sum=$(remote_exec "sha256sum '${REMOTE_DIR}/.${JAR_NAME}.new' | cut -d' ' -f1")
  if [ "$src_sum" != "$dst_sum" ]; then
    echo "传输校验失败: src=${src_sum} dst=${dst_sum}" >&2
    return 1
  fi
  echo "sha256: ${dst_sum}"
  echo "远端大小: $(remote_exec "ls -lh '${REMOTE_DIR}/.${JAR_NAME}.new' | awk '{print \$5}'")"
}

swap_jar() {
  remote_exec "set -e
cd '${REMOTE_DIR}'
mkdir -p back
test -f '${JAR_NAME}' || { echo '部署目录没有旧 ${JAR_NAME}' >&2; exit 1; }
test -f '.${JAR_NAME}.new' || { echo '临时新 jar 不存在' >&2; exit 1; }
ts=\$(date +%Y%m%d%H%M%S)
cp -p '${JAR_NAME}' \"back/${JAR_NAME}.\$ts\"
echo \"已备份: back/${JAR_NAME}.\$ts\"
mv -f '.${JAR_NAME}.new' '${JAR_NAME}'
echo \"已替换: ${JAR_NAME}\"
ls -1t back/* 2>/dev/null | tail -n +$(( ${BACKUP_KEEP} + 1 )) | while read -r f; do
  echo \"删除旧备份: \$f\"
  rm -f \"\$f\"
done
echo \"备份数量: \$(find back -maxdepth 1 -type f | wc -l)\"
ls -lht back/ | head -7"
}

restart_and_verify() {
  local checks
  checks=$(( STARTUP_TIMEOUT / 2 ))
  remote_exec "set -e
cd '${REMOTE_DIR}'
./restart.sh
echo '等待健康检查 http://127.0.0.1:${HTTP_PORT}${HEALTH_PATH} ...'
ready=0
for i in \$(seq 1 ${checks}); do
  code=\$(curl -s -o /dev/null -m 5 -w '%{http_code}' 'http://127.0.0.1:${HTTP_PORT}${HEALTH_PATH}' || true)
  if [ \"\$code\" = '200' ]; then
    echo \"健康检查通过（等待 \${i} 轮，共 \$((i * 2))s）\"
    ready=1
    break
  fi
  sleep 2
done
if [ \"\$ready\" -ne 1 ]; then
  echo '健康检查在 ${STARTUP_TIMEOUT}s 内未通过' >&2
  tail -n 40 nohup.out 2>/dev/null || true
  exit 1
fi
pid=\$(ps -ef | grep '[k]oca-authcenter-7.0.1.jar' | awk '{print \$2}' | head -1)
echo \"进程 PID: \$pid\"
echo \"HTTP ${HEALTH_PATH}: 200\"
printf '健康响应: '
curl -sS -m 10 'http://127.0.0.1:${HTTP_PORT}${HEALTH_PATH}'
printf '\\n最新日志:\\n'
tail -n 20 nohup.out 2>/dev/null || true"
}

printf 'KOCA AuthCenter 后端离线构建部署\n  构建机: %s\n  部署机: %s\n' "$BUILD_HOST" "$DEPLOY_HOST"
printf '  模块: %s\n  产物: %s\n' "$MODULE_DIR" "$JAR_NAME"

stage "环境检查" preflight

if [ "$DO_PULL" -eq 1 ]; then
  stage "1/6 拉取代码" pull_code
else
  printf '\n（跳过 git pull）\n'
fi

if [ "$DO_BUILD" -eq 1 ]; then
  stage "2/6 离线构建" build_offline
else
  printf '\n（跳过构建，复用已有 target/%s）\n' "$JAR_NAME"
fi

stage "3/6 校验构建产物" check_jar

if [ "$DO_DEPLOY" -eq 1 ]; then
  if [ "$ASSUME_YES" -ne 1 ]; then
    printf '\n将备份并替换 %s:%s/%s，然后 restart.sh。继续？[y/N] ' "$DEPLOY_HOST" "$REMOTE_DIR" "$JAR_NAME"
    read -r ans
    case "$ans" in
      y|Y|yes|YES) ;;
      *) echo "已取消"; exit 0 ;;
    esac
  fi
  stage "4/6 传输 jar" transfer_jar
  stage "5/6 备份替换" swap_jar
  stage "6/6 重启并健康检查" restart_and_verify
else
  printf '\n（--skip-deploy：不传输、不替换、不重启）\n'
fi

TOTAL_END=$(now)
TOTAL_SECS=$(elapsed "$TOTAL_START" "$TOTAL_END")

printf '\n══════════════ 耗时汇总 ══════════════\n'
i=0
while [ "$i" -lt "${#STAGE_NAMES[@]}" ]; do
  printf '  %s %8ss\n' "$(pad "${STAGE_NAMES[$i]}" 26)" "${STAGE_SECS[$i]}"
  i=$((i + 1))
done
printf '  %s %8s\n' "$(pad '────────────────────────────' 26)" '────────'
printf '  %s %8ss\n' "$(pad '总计' 26)" "$TOTAL_SECS"
printf '══════════════════════════════════════\n'
if [ "$DO_DEPLOY" -eq 1 ]; then
  printf '部署完成 ✅  http://%s:%s%s\n' "${DEPLOY_HOST#*@}" "$HTTP_PORT" "$HEALTH_PATH"
else
  printf '构建完成 ✅（未部署）\n'
fi