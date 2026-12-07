#!/usr/bin/env bash
set -euo pipefail

type=""
module=""
reason=""
summary=""
verification=""
files_arg=""
scope_arg=""

# 解析命令参数，确保提交标题和正文所需字段均由调用方明确提供。
parse_arguments() {
  # 第一步：逐项读取参数并保存对应值。
  while (($# > 0)); do
    case "$1" in
      --type) type="${2:-}"; shift 2 ;;
      --module) module="${2:-}"; shift 2 ;;
      --reason) reason="${2:-}"; shift 2 ;;
      --summary) summary="${2:-}"; shift 2 ;;
      --verification) verification="${2:-}"; shift 2 ;;
      --files) files_arg="${2:-}"; shift 2 ;;
      --scope) scope_arg="${2:-}"; shift 2 ;;
      *) echo "unknown argument: $1" >&2; exit 2 ;;
    esac
  done
}

# 校验提交信息字段，避免生成缺少原因、范围或验证结果的提交。
validate_fields() {
  # 第一步：限制 type 为团队允许的标准动作。
  case "$type" in
    feat|fix|refactor|test|docs|chore) ;;
    *) echo "invalid or missing --type" >&2; exit 2 ;;
  esac
  # 第二步：逐项检查中文模块、修改原因、代码说明和验证结果。
  [[ -n "$module" ]] || { echo "missing --module" >&2; exit 2; }
  [[ -n "$reason" ]] || { echo "missing --reason" >&2; exit 2; }
  [[ -n "$summary" ]] || { echo "missing --summary" >&2; exit 2; }
  [[ -n "$verification" ]] || { echo "missing --verification" >&2; exit 2; }
}

# 读取待提交文件；测试可传入显式列表，正常提交读取 Git 暂存区。
load_files() {
  # 第一步：优先使用测试或人工检查传入的逗号分隔文件列表。
  if [[ -n "$files_arg" ]]; then
    tr ',' '\n' <<<"$files_arg"
    return
  fi
  # 第二步：从暂存区读取新增、复制、修改和重命名文件。
  git diff --cached --name-only --diff-filter=ACMR
}

# 判断单个文件是否属于前端代码或前端测试。
is_frontend_file() {
  local file="$1"
  # 第一步：优先识别 webapp、frontend 等明确前端目录。
  [[ "$file" == webapp/* || "$file" == frontend/* ]] && return 0
  # 第二步：识别仓库其他位置的典型前端源码扩展名。
  [[ "$file" =~ \.(vue|ts|tsx|js|jsx|css|scss|less)$ ]]
}

# 判断单个文件是否属于后端代码、数据库脚本或后端测试。
is_backend_file() {
  local file="$1"
  # 第一步：识别 webapi、backend 和 db 等明确后端目录。
  [[ "$file" == webapi/* || "$file" == backend/* || "$file" == db/* ]] && return 0
  # 第二步：识别仓库其他位置的 Java、SQL 和 MyBatis 映射文件。
  [[ "$file" =~ \.(java|sql)$ ]] && return 0
  [[ "$file" =~ (^|/)mybatis/.+\.xml$ ]]
}

# 判断单个文件是否属于需求、设计、实施计划等项目业务文档。
is_business_document() {
  local file="$1"
  # 第一步：识别团队约定的业务文档根目录。
  # 1.1 document 保存按客户和模块归档的正式需求与设计文档。
  [[ "$file" == document/* ]] && return 0
  # 1.2 docs 保存设计、计划、测试用例和迁移说明等研发文档。
  [[ "$file" == docs/* ]] && return 0
  # 第二步：根目录下的 Markdown 文档也按后端文档处理。
  # 2.1 仅识别文档扩展名，避免把技能、脚本等工具文件误判为业务文档。
  [[ "$file" != */* && "$file" =~ \.(md|doc|docx|pdf)$ ]]
}

# 根据文件集合计算提交范围，只有真实跨端代码才标记为前后端。
classify_scope() {
  local has_frontend=0
  local has_backend=0
  local has_business_document=0
  local file
  # 第一步：没有可分类代码时，允许使用已经由用户明确确认的范围。
  if [[ -n "$scope_arg" ]]; then
    case "$scope_arg" in
      前端|后端|前后端) echo "$scope_arg"; return ;;
      *) echo "invalid --scope: $scope_arg" >&2; exit 2 ;;
    esac
  fi
  # 第二步：遍历文件并分别记录前端和后端代码是否出现。
  while IFS= read -r file; do
    [[ -n "$file" ]] || continue
    is_frontend_file "$file" && has_frontend=1
    is_backend_file "$file" && has_backend=1
    is_business_document "$file" && has_business_document=1
  done
  # 第三步：按实际组合返回唯一合法的 AIGC 范围前缀。
  if ((has_frontend == 1 && has_backend == 1)); then
    echo "前后端"
  elif ((has_frontend == 1)); then
    echo "前端"
  elif ((has_backend == 1)); then
    echo "后端"
  elif ((has_business_document == 1)); then
    # 纯需求、设计和实施文档按团队规范归类为后端提交。
    echo "后端"
  else
    echo "cannot classify staged files as frontend or backend" >&2
    exit 3
  fi
}

# 生成可直接用于 git commit 的标题与正文，正文按无空格编号列表输出。
build_message() {
  local scope="$1"
  # 第一步：输出包含范围、动作、中文模块和修改原因的标题。
  printf 'AIGC%s：%s(%s)：%s\n\n' "$scope" "$type" "$module" "$reason"
  # 第二步：每项独占一行，严格使用 -1.、-2. 格式。
  printf '%s\n' "-1.$summary" "-2.$verification"
}

# 主流程：解析参数、校验字段、识别暂存范围并输出最终提交信息。
main() {
  # 第一步：解析并校验调用参数。
  parse_arguments "$@"
  validate_fields
  # 第二步：读取文件并根据真实代码范围分类。
  local files
  files="$(load_files)"
  [[ -n "$files" ]] || { echo "no staged files" >&2; exit 3; }
  local scope
  scope="$(printf '%s\n' "$files" | classify_scope)"
  # 第三步：输出规范化标题和正文。
  build_message "$scope"
}

main "$@"
