#!/usr/bin/env bash
# KOCA backend offline build + deploy with per-stage timing.
# Runs on the operator machine and orchestrates build/deploy hosts over SSH.
set -euo pipefail

BUILD_HOST="${BUILD_HOST:-root@192.168.60.71}"
DEPLOY_HOST="${DEPLOY_HOST:-tsgz@192.168.72.113}"
REPO_DIR="${REPO_DIR:-/home/jzjk/tsgz/kicdgp_server_deploy}"
MODULE_DIR="${MODULE_DIR:-${REPO_DIR}/webapi/koca-server-situation}"
MAVEN_HOME="${MAVEN_HOME:-/home/jzjk/tsgz/tools/apache-maven-3.9.9}"
MAVEN_SETTINGS="${MAVEN_SETTINGS:-/home/jzjk/tsgz/.m2/settings.xml}"
GIT_USER="${GIT_USER:-luojiacheng}"
GIT_PASS="${GIT_PASS:-luojiacheng}"
GIT_BRANCH="${GIT_BRANCH:-master}"
REMOTE_DIR="${REMOTE_DIR:-/home/tsgz/moudle/koca-server-situation}"
JAR_NAME="${JAR_NAME:-koca-server-situation-1.0-SNAPSHOT.jar}"
BACKUP_KEEP="${BACKUP_KEEP:-5}"
HTTP_PORT="${HTTP_PORT:-8098}"
CONTEXT_PATH="${CONTEXT_PATH:-/it-situation}"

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
  MODULE_DIR=$REPO_DIR/webapi/koca-server-situation
  MAVEN_HOME=/home/jzjk/tsgz/tools/apache-maven-3.9.9
  MAVEN_SETTINGS=/home/jzjk/tsgz/.m2/settings.xml
  GIT_USER=luojiacheng
  GIT_PASS=luojiacheng
  GIT_BRANCH=master
  REMOTE_DIR=/home/tsgz/moudle/koca-server-situation
  JAR_NAME=koca-server-situation-1.0-SNAPSHOT.jar
  BACKUP_KEEP=5
  HTTP_PORT=8098
  CONTEXT_PATH=/it-situation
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

stage() {
  local name="$1"; shift
  local t0 t1 secs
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
  printf '\n✘ 部署失败（退出码 %s）\n' "$code" >&2
  exit "$code"
}
trap on_error ERR

pull_code() {
  ssh "${SSH_OPTS[@]}" "$BUILD_HOST" "set -e
cd '${REPO_DIR}'
echo \"分支: \$(git rev-parse --abbrev-ref HEAD)  远端: \$(git remote get-url origin)\"
GIT_USER='${GIT_USER}' GIT_PASS='${GIT_PASS}' git \
  -c credential.helper= \
  -c 'credential.helper=!f() { echo username=\$GIT_USER; echo password=\$GIT_PASS; }; f' \
  pull --ff-only origin '${GIT_BRANCH}'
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
  dst_sum=$(ssh "${SSH_OPTS[@]}" "$DEPLOY_HOST" "sha256sum '${REMOTE_DIR}/.${JAR_NAME}.new' | cut -d' ' -f1")
  if [ "$src_sum" != "$dst_sum" ]; then
    echo "传输校验失败: src=${src_sum} dst=${dst_sum}" >&2
    return 1
  fi
  echo "sha256: ${dst_sum}"
  echo "远端: $(ssh "${SSH_OPTS[@]}" "$DEPLOY_HOST" "ls -lh '${REMOTE_DIR}/.${JAR_NAME}.new' | awk '{print \$5}'")"
}

swap_jar() {
  ssh "${SSH_OPTS[@]}" "$DEPLOY_HOST" "set -e
cd '${REMOTE_DIR}'
ts=\$(date +%Y%m%d%H%M%S)
cp -p '${JAR_NAME}' \"back/${JAR_NAME}.\$ts\"
echo \"已备份: back/${JAR_NAME}.\$ts\"
mv -f '.${JAR_NAME}.new' '${JAR_NAME}'
echo \"已替换: ${JAR_NAME}\"
# 只保留最近 ${BACKUP_KEEP} 个备份
ls -1t back/* 2>/dev/null | tail -n +$(( ${BACKUP_KEEP} + 1 )) | while read -r f; do
  echo \"删除旧备份: \$f\"
  rm -f \"\$f\"
done
echo \"备份数量: \$(ls -1 back/ | wc -l)\"
ls -lht back/ | head -7"
}

restart_service() {
  ssh "${SSH_OPTS[@]}" "$DEPLOY_HOST" "set -e
cd '${REMOTE_DIR}'
./restart.sh
echo '等待端口 ${HTTP_PORT} ...'
for i in \$(seq 1 300); do
  if (echo > /dev/tcp/127.0.0.1/${HTTP_PORT}) 2>/dev/null; then
    echo \"端口 ${HTTP_PORT} 已监听（等待 \${i} 轮）\"
    exit 0
  fi
  sleep 2
done
echo '端口 ${HTTP_PORT} 在 600s 内未监听' >&2
exit 1"
}

verify_service() {
  ssh "${SSH_OPTS[@]}" "$DEPLOY_HOST" "set -e
echo \"进程: \$(ps -ef | grep '[k]oca-server-situation-1.0-SNAPSHOT.jar' | awk '{print \$2}' | head -1)\"
code=\$(curl -s -o /dev/null -m 10 -w '%{http_code}' 'http://127.0.0.1:${HTTP_PORT}${CONTEXT_PATH}')
echo \"HTTP ${CONTEXT_PATH}: \$code\"
case \"\$code\" in 200|301|302|401|403) ;; *) exit 1;; esac
tail -3 '\$(ls -t log/*.log 2>/dev/null | head -1)' 2>/dev/null || true"
}

printf 'KOCA 后端离线构建部署\n  构建机: %s\n  部署机: %s\n' "$BUILD_HOST" "$DEPLOY_HOST"
printf '  产物: %s\n' "$JAR_NAME"

if [ "$DO_PULL" -eq 1 ]; then
  stage "1/5 拉取代码" pull_code
else
  printf '\n（跳过 git pull）\n'
fi

if [ "$DO_BUILD" -eq 1 ]; then
  stage "2/5 离线构建" build_offline
else
  printf '\n（跳过构建，复用已有 target/%s）\n' "$JAR_NAME"
fi

stage "校验构建产物" check_jar

if [ "$DO_DEPLOY" -eq 1 ]; then
  if [ "$ASSUME_YES" -ne 1 ]; then
    printf '\n将备份并替换 %s:%s/%s，然后 restart.sh。继续？[y/N] ' "$DEPLOY_HOST" "$REMOTE_DIR" "$JAR_NAME"
    read -r ans
    case "$ans" in
      y|Y|yes|YES) ;;
      *) echo "已取消"; exit 0 ;;
    esac
  fi
  stage "3/5 传输 jar" transfer_jar
  stage "4/5 备份替换" swap_jar
  stage "5/5 重启服务" restart_service
  stage "验证服务" verify_service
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
  printf '部署完成 ✅  http://%s:%s%s\n' "${DEPLOY_HOST#*@}" "$HTTP_PORT" "$CONTEXT_PATH"
else
  printf '构建完成 ✅（未部署）\n'
fi
