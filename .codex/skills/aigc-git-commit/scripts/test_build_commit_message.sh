#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
SKILL_SCRIPT="$SCRIPT_DIR/build_commit_message.sh"

# 验证提交信息生成器的三类范围判断、正文输出和拒绝规则。
main() {
  # 第一步：确认技能脚本已经创建并具备可执行入口。
  test -x "$SKILL_SCRIPT"

  # 第二步：验证显式文件列表能够正确区分前端、后端和前后端改动。
  local front_output
  local back_output
  local both_output
  front_output=$("$SKILL_SCRIPT" --files "webapp/src/a.vue" --type feat --module "本体平台" --reason "增加页面" --summary "新增页面。" --verification "前端测试通过。")
  back_output=$("$SKILL_SCRIPT" --files "webapi/a.java,db/a.sql" --type fix --module "本体平台" --reason "修复租户隔离" --summary "修复查询条件。" --verification "后端测试通过。")
  both_output=$("$SKILL_SCRIPT" --files "webapp/src/a.vue,webapi/a.java" --type feat --module "本体平台" --reason "打通管理流程" --summary "新增接口和页面。" --verification "前后端测试通过。")

  grep -q '^AIGC前端：feat(本体平台)：增加页面$' <<<"$front_output"
  grep -q '^AIGC后端：fix(本体平台)：修复租户隔离$' <<<"$back_output"
  grep -q '^AIGC前后端：feat(本体平台)：打通管理流程$' <<<"$both_output"

  # 第三步：验证正文包含代码范围、行为变化与验证结果。
  grep -q '^-1.新增页面。$' <<<"$front_output"
  grep -q '^-2.前端测试通过。$' <<<"$front_output"

  # 第四步：验证业务文档默认归类为后端，非法动作和缺少验证结果时仍被拒绝。
  local docs_output
  docs_output=$("$SKILL_SCRIPT" --files "document/01.需求/中信建投/本体论/本体平台需求文档.md,docs/design/本体平台设计说明.md" --type docs --module "本体平台" --reason "归档需求和设计" --summary "新增中文业务文档。" --verification "文档检查通过。")
  grep -q '^AIGC后端：docs(本体平台)：归档需求和设计$' <<<"$docs_output"
  assert_rejected --files "webapp/src/a.vue" --type feature --module "本体平台" --reason "增加页面" --summary "新增页面。" --verification "前端测试通过。"
  assert_rejected --files "webapi/a.java" --type feat --module "本体平台" --reason "增加接口" --summary "新增接口。" --verification ""

  # 第五步：验证用户明确范围后，纯技能或文档提交可以按指定范围生成。
  local explicit_output
  explicit_output=$("$SKILL_SCRIPT" --files ".codex/skills/aigc-git-commit/SKILL.md" --scope "前后端" --type feat --module "Git提交规范" --reason "统一机器人提交方式" --summary "新增项目技能。" --verification "技能验证通过。")
  grep -q '^AIGC前后端：feat(Git提交规范)：统一机器人提交方式$' <<<"$explicit_output"
}

# 执行预期失败的生成命令，若意外成功则立即终止测试。
assert_rejected() {
  # 第一步：执行命令并屏蔽预期的错误输出。
  if "$SKILL_SCRIPT" "$@" >/dev/null 2>&1; then
    # 第二步：意外成功表示拒绝规则失效，返回失败状态。
    echo "expected command to be rejected" >&2
    exit 1
  fi
}

main "$@"
