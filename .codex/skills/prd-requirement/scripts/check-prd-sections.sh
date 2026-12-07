#!/usr/bin/env bash
# 用法: ./scripts/check-prd-sections.sh <prd.md 路径>
# 输出缺失的必选节，供 prd-requirement 技能并入符合性检查。

FILE="${1:-}"
if [ -z "$FILE" ] || [ ! -f "$FILE" ]; then
echo"Usage: $0 <path-to-prd.md>"
exit 1
fi

echo"=== PRD 必选节检查 ==="
for section in 背景与问题 目标与成功指标 用户与场景 功能需求 范围与边界 验收标准; do
if grep -qE "^## *$section""$FILE" 2>/dev/null; then
    echo"✓ $section"
else
    echo"✗ 缺失: $section"
fi
done