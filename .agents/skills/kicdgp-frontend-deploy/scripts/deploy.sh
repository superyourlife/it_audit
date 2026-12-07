#!/usr/bin/env bash
# KICDGP frontend: pull + esbuild build + package + deploy, with per-stage timing.
# Runs on the operator machine and orchestrates the build/deploy hosts over SSH.
set -euo pipefail

BUILD_HOST="${BUILD_HOST:-root@192.168.60.71}"
DEPLOY_HOST="${DEPLOY_HOST:-tsgz@192.168.72.113}"
REPO_DIR="${REPO_DIR:-/home/jzjk/tsgz/kicdgp_server_deploy}"
WEBAPP_DIR="${WEBAPP_DIR:-${REPO_DIR}/webapp}"
GIT_USER="${GIT_USER:-luojiacheng}"
GIT_PASS="${GIT_PASS:-luojiacheng}"
GIT_BRANCH="${GIT_BRANCH:-master}"
REMOTE_ZIP="${REMOTE_ZIP:-/usr/local/dist.zip}"
REMOTE_DIR="${REMOTE_DIR:-/usr/local/frontend}"
HTTP_PORT="${HTTP_PORT:-3100}"
LOCAL_ZIP="${LOCAL_ZIP:-/tmp/kicdgp-dist.$$.zip}"
BUILD_LOG="${BUILD_LOG:-/tmp/kicdgp-frontend-build.$$.log}"

DO_PULL=1
DO_BUILD=1
ASSUME_YES=0

SSH_OPTS=(-o BatchMode=yes -o ConnectTimeout=10)

usage() {
  cat <<'EOF'
用法: bash scripts/deploy.sh [选项]

  --skip-pull      跳过 git pull，直接用构建机上的当前代码
  --skip-build     跳过构建，直接使用构建机上的 dist
  -y, --yes        跳过替换 frontend 前的确认
  -h, --help       显示帮助

环境变量（默认值）:
  BUILD_HOST=root@192.168.60.71
  DEPLOY_HOST=tsgz@192.168.72.113
  REPO_DIR=/home/jzjk/tsgz/kicdgp_server_deploy
  WEBAPP_DIR=$REPO_DIR/webapp
  GIT_USER=luojiacheng
  GIT_PASS=luojiacheng
  GIT_BRANCH=master
  REMOTE_ZIP=/usr/local/dist.zip
  REMOTE_DIR=/usr/local/frontend
  HTTP_PORT=3100
EOF
}

while [ $# -gt 0 ]; do
  case "$1" in
    --skip-pull) DO_PULL=0 ;;
    --skip-build) DO_BUILD=0 ;;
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
  ssh "${SSH_OPTS[@]}" "$BUILD_HOST" \
    env REPO_DIR="$REPO_DIR" GIT_USER="$GIT_USER" GIT_PASS="$GIT_PASS" GIT_BRANCH="$GIT_BRANCH" \
    bash -s <<'PULL'
set -euo pipefail
cd "$REPO_DIR"
test -z "$(git status --porcelain --untracked-files=no)" || {
  echo "构建仓库存在已跟踪文件的未提交修改，停止部署：" >&2
  git status --short --untracked-files=no >&2
  exit 1
}
echo "分支: $(git rev-parse --abbrev-ref HEAD)  远端: $(git remote get-url origin)"
GIT_USER="$GIT_USER" GIT_PASS="$GIT_PASS" git \
  -c credential.helper= \
  -c 'credential.helper=!f() { echo username=$GIT_USER; echo password=$GIT_PASS; }; f' \
  pull --ff-only origin "$GIT_BRANCH"
echo "当前提交: $(git log --oneline -1)"
PULL
}

build_frontend() {
  ssh "${SSH_OPTS[@]}" "$BUILD_HOST" \
    env WEBAPP_DIR="$WEBAPP_DIR" BUILD_LOG="$BUILD_LOG" \
    bash -s <<'BUILD'
set -euo pipefail
cd "$WEBAPP_DIR"
test -d node_modules || {
  echo '缺少 node_modules：按 SKILL.md 的说明安装依赖，本次不自动安装' >&2
  exit 1
}
CONFIG_FILE="vite.deploy.$$.ts"
trap 'rm -f "$CONFIG_FILE"' EXIT
cp vite.config.ts "$CONFIG_FILE"
python3 - "$CONFIG_FILE" <<'PY'
from pathlib import Path
import sys
path = Path(sys.argv[1])
text = path.read_text()
needle = "  build: {\n"
if needle not in text:
    raise SystemExit("vite.config.ts 中未找到 build 配置")
text = text.replace(needle, needle + '    minify: "esbuild",\n', 1)
path.write_text(text)
PY
export CONFIG=browser
export NODE_ENV=production
export NODE_OPTIONS=--max-old-space-size=16384
if ! pnpm exec vite build --config "$CONFIG_FILE" > "$BUILD_LOG" 2>&1; then
  echo "前端构建失败，日志末尾：" >&2
  tail -100 "$BUILD_LOG" >&2
  exit 1
fi
tail -25 "$BUILD_LOG"
BUILD
}

package_dist() {
  ssh "${SSH_OPTS[@]}" "$BUILD_HOST" \
    env WEBAPP_DIR="$WEBAPP_DIR" LOCAL_ZIP="$LOCAL_ZIP" \
    bash -s <<'PACKAGE'
set -euo pipefail
cd "$WEBAPP_DIR"
test -d dist || { echo 'dist 不存在，先构建' >&2; exit 1; }
test -f dist/index.html || { echo 'dist/index.html 不存在，拒绝打包' >&2; exit 1; }
rm -f "$LOCAL_ZIP"
zip -r -q "$LOCAL_ZIP" dist
printf 'dist: %s, 文件数: %s\n' "$(du -sh dist | cut -f1)" "$(find dist -type f | wc -l)"
printf 'zip: %s\n' "$(du -sh "$LOCAL_ZIP" | cut -f1)"
printf 'sha256: %s\n' "$(sha256sum "$LOCAL_ZIP" | cut -d' ' -f1)"
PACKAGE
}

transfer_zip() {
  ssh "${SSH_OPTS[@]}" "$BUILD_HOST" \
    env LOCAL_ZIP="$LOCAL_ZIP" DEPLOY_HOST="$DEPLOY_HOST" REMOTE_ZIP="$REMOTE_ZIP" \
    bash -s <<'TRANSFER'
set -euo pipefail
scp -O -q -o BatchMode=yes -o ConnectTimeout=10 "$LOCAL_ZIP" "$DEPLOY_HOST:$REMOTE_ZIP"
src_sum=$(sha256sum "$LOCAL_ZIP" | cut -d' ' -f1)
dst_sum=$(ssh -o BatchMode=yes -o ConnectTimeout=10 "$DEPLOY_HOST" "sha256sum '$REMOTE_ZIP'" | cut -d' ' -f1)
if [ "$src_sum" != "$dst_sum" ]; then
  echo "传输校验失败: src=$src_sum dst=$dst_sum" >&2
  exit 1
fi
printf '远端: %s\n' "$(ssh -o BatchMode=yes -o ConnectTimeout=10 "$DEPLOY_HOST" "ls -lh '$REMOTE_ZIP' | awk '{print \$5}'")"
printf 'sha256: %s\n' "$dst_sum"
TRANSFER
}

swap_frontend() {
  ssh "${SSH_OPTS[@]}" "$BUILD_HOST" \
    env DEPLOY_HOST="$DEPLOY_HOST" REMOTE_ZIP="$REMOTE_ZIP" REMOTE_DIR="$REMOTE_DIR" \
    bash -s <<'OUTER_SWAP'
set -euo pipefail
ssh -o BatchMode=yes -o ConnectTimeout=10 "$DEPLOY_HOST" \
  env REMOTE_ZIP="$REMOTE_ZIP" REMOTE_DIR="$REMOTE_DIR" bash -s <<'SWAP'
set -euo pipefail
STAGE_DIR="/usr/local/.dist-staging.$$"
PREVIOUS="${REMOTE_DIR}.previous"
ROLLBACK=0
cleanup() {
  rm -rf "$STAGE_DIR"
  if [ "$ROLLBACK" -eq 1 ] && [ ! -d "$REMOTE_DIR" ] && [ -d "$PREVIOUS" ]; then
    mv "$PREVIOUS" "$REMOTE_DIR"
    echo '检测到切换失败，已恢复旧前端。' >&2
  fi
}
trap cleanup EXIT
test -d "$REMOTE_DIR" || { echo "旧前端目录不存在: $REMOTE_DIR" >&2; exit 1; }
rm -rf "$STAGE_DIR" "$PREVIOUS"
mkdir -p "$STAGE_DIR"
unzip -q -o "$REMOTE_ZIP" -d "$STAGE_DIR"
test -f "$STAGE_DIR/dist/index.html" || { echo '压缩包内缺少 dist/index.html' >&2; exit 1; }
mv "$REMOTE_DIR" "$PREVIOUS"
ROLLBACK=1
mv "$STAGE_DIR/dist" "$REMOTE_DIR"
ROLLBACK=0
rm -rf "$STAGE_DIR"
trap - EXIT
printf 'frontend: %s, 文件数: %s\n' "$(du -sh "$REMOTE_DIR" | cut -f1)" "$(find "$REMOTE_DIR" -type f | wc -l)"
printf 'previous: %s\n' "$PREVIOUS"
SWAP
OUTER_SWAP
}

verify_frontend() {
  ssh "${SSH_OPTS[@]}" "$BUILD_HOST" \
    env DEPLOY_HOST="$DEPLOY_HOST" REMOTE_DIR="$REMOTE_DIR" HTTP_PORT="$HTTP_PORT" \
    bash -s <<'OUTER_VERIFY'
set -euo pipefail
ssh -o BatchMode=yes -o ConnectTimeout=10 "$DEPLOY_HOST" \
  env REMOTE_DIR="$REMOTE_DIR" HTTP_PORT="$HTTP_PORT" bash -s <<'VERIFY'
set -euo pipefail
PREVIOUS="${REMOTE_DIR}.previous"
FAILED=1
restore_on_failure() {
  if [ "$FAILED" -eq 1 ] && [ -d "$PREVIOUS" ]; then
    rm -rf "$REMOTE_DIR"
    mv "$PREVIOUS" "$REMOTE_DIR"
    echo '前端验证失败，已恢复旧目录。' >&2
  fi
}
trap restore_on_failure EXIT
code=$(curl -s -o /dev/null -m 8 -w '%{http_code}' "http://127.0.0.1:${HTTP_PORT}/")
echo "index: http=$code"
[ "$code" = '200' ]
asset=$(curl -s -m 8 "http://127.0.0.1:${HTTP_PORT}/" | grep -oE '/assets/[^"[:space:]]+\.js' | head -1)
echo "asset: ${asset:-未找到}"
[ -n "$asset" ]
code2=$(curl -s -o /dev/null -m 10 -w '%{http_code}' "http://127.0.0.1:${HTTP_PORT}${asset}")
echo "asset: http=$code2"
[ "$code2" = '200' ]
FAILED=0
rm -rf "$PREVIOUS"
trap - EXIT
VERIFY
OUTER_VERIFY
}

printf 'KICDGP 前端部署\n  构建机: %s\n  部署机: %s\n' "$BUILD_HOST" "$DEPLOY_HOST"
if [ "$DO_PULL" -eq 1 ] && [ "$DO_BUILD" -eq 1 ]; then
  STEPS='pull + esbuild build + package + transfer + swap + verify'
elif [ "$DO_BUILD" -eq 1 ]; then
  STEPS='esbuild build + package + transfer + swap + verify'
else
  STEPS='package + transfer + swap + verify'
fi
printf '  步骤: %s\n' "$STEPS"

if [ "$DO_PULL" -eq 1 ]; then
  stage "1/5 拉取代码" pull_code
else
  printf '\n（跳过 git pull）\n'
fi

if [ "$DO_BUILD" -eq 1 ]; then
  stage "2/5 生产构建" build_frontend
else
  printf '\n（跳过构建，复用构建机上的 dist）\n'
fi

stage "3/5 打包 dist" package_dist

if [ "$ASSUME_YES" -ne 1 ]; then
  printf '\n将替换 %s:%s；验证失败会自动恢复，成功后删除旧目录。继续？[y/N] ' "$DEPLOY_HOST" "$REMOTE_DIR"
  read -r ans
  case "$ans" in
    y|Y|yes|YES) ;;
    *) echo "已取消"; exit 0 ;;
  esac
fi

stage "4/5 传输到部署机" transfer_zip
stage "5/5 解压替换" swap_frontend
stage "验证 nginx" verify_frontend

TOTAL_END=$(now)
TOTAL_SECS=$(elapsed "$TOTAL_START" "$TOTAL_END")

printf '\n══════════════ 部署耗时汇总 ══════════════\n'
i=0
while [ "$i" -lt "${#STAGE_NAMES[@]}" ]; do
  printf '  %s %8ss\n' "$(pad "${STAGE_NAMES[$i]}" 30)" "${STAGE_SECS[$i]}"
  i=$((i + 1))
done
printf '  %s %8s\n' "$(pad '──────────────────────────────' 30)" '────────'
printf '  %s %8ss\n' "$(pad '总计' 30)" "$TOTAL_SECS"
printf '══════════════════════════════════════════\n'
printf '部署完成 ✅  http://%s:%s/\n' "${DEPLOY_HOST#*@}" "$HTTP_PORT"
