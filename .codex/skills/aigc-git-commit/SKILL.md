---
name: aigc-git-commit
description: Use when creating, amending, or preparing Git commits in this repository after frontend, backend, database, test, or documentation changes.
---

# AIGC Git Commit

## Overview

Inspect the staged diff, keep the commit focused, select the AIGC scope from actual code changes, verify the work, and create a structured Chinese commit message.

## Required Workflow

1. Run `git status --short` and `git diff --cached --stat`.
2. Stage only files belonging to one independently reviewable change. Never stage unrelated user changes.
3. Run focused verification for the staged change and record the real result. Never claim unrun tests.
4. Generate the message with `scripts/build_commit_message.sh`.
5. Review the generated subject/body against the staged diff.
6. Commit with the generated subject and body.
7. Report the commit hash and verification result.

## Scope Classification

- Use `AIGC前端` when staged code changes contain Vue, TypeScript, JavaScript, styles, or frontend tests only.
- Use `AIGC后端` when staged code changes contain Java, SQL, MyBatis XML, backend configuration, or backend tests only.
- Use `AIGC前后端` only when the same commit contains both frontend and backend code.
- Treat ordinary requirement, design, implementation-plan, testcase, and migration documents under `document/` or `docs/` as `AIGC后端` by default.
- Let documentation attached to a frontend or cross-stack code change follow the actual code scope.
- If no frontend/backend code or ordinary business document is staged, stop and ask for an explicit scope; after confirmation pass `--scope 前端|后端|前后端`.

## Commit Format

```text
AIGC<前端|后端|前后端>：<type>(<中文模块>)：<修改原因>

-1.<代码范围和行为变化>
-2.<验证结果>
```

Use `feat`, `fix`, `refactor`, `test`, `docs`, or `chore` for `type`. Always use ASCII parentheses `()` around the module; never use Chinese parentheses `（）`. The subject explains why the change exists. The body is a numbered hyphen list: every item occupies one line and starts exactly with `-1.`, `-2.`, and so on, without a space between `-` and the number.

## Message Builder

Generate from staged files:

```bash
.codex/skills/aigc-git-commit/scripts/build_commit_message.sh \
  --type feat \
  --module "本体平台" \
  --reason "提供本体基础管理能力" \
  --summary "新增本体查询、新增、修改和删除接口。" \
  --verification "OntologyServiceImplTest 和 OntologyControllerTest 通过。"
```

For skill validation only, `--files` accepts a comma-separated file list instead of reading the Git index.
Use `--scope` only after the user explicitly confirms the scope for a tooling- or documentation-only commit.

Validate the bundled classifier after changing this skill:

```bash
.codex/skills/aigc-git-commit/scripts/test_build_commit_message.sh
```

## Commit Command

Use the two output sections exactly:

```bash
git commit -m "AIGC后端：feat(本体平台)：提供本体基础管理能力" \
  -m $'-1.新增本体查询、新增、修改和删除接口。\n-2.OntologyServiceImplTest 和 OntologyControllerTest 通过。'
```

## Stop Conditions

Do not commit when:

- the staged set mixes unrelated changes;
- no frontend/backend scope can be determined;
- `type`, Chinese module, reason, summary, or verification is missing;
- the reason merely says “修改代码” or repeats a filename;
- the verification text claims results that were not run;
- unresolved conflicts or failing required tests remain.
