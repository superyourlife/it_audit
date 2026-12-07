---
name: kicdgp-frontend-deploy
description: Pull, build and deploy the KICDGP webapp frontend to the internal frontend server, printing elapsed time for every stage. Use when updating /usr/local/frontend on 192.168.72.113, rebuilding webapp/dist, or diagnosing a slow/failed frontend deploy.
metadata:
  short-description: 拉代码、构建并部署 KICDGP 前端
---

# KICDGP 前端部署

本技能从构建机拉取最新 `master`，构建 `webapp/dist`，直接传到前端机并替换 `/usr/local/frontend`。每个阶段打印耗时。依赖安装不在部署流程内，`webapp/node_modules` 应已存在。

## 拓扑

| 角色 | 主机 | 路径 |
|---|---|---|
| 构建机 | `root@192.168.60.71` | 仓库 `/home/jzjk/tsgz/kicdgp_server_deploy`，应用 `webapp/` |
| 前端机 | `tsgz@192.168.72.113` | `/usr/local/dist.zip` → `/usr/local/frontend` |

关键约束：

- 只能在前端机之外的构建机构建。前端机内存有限且运行多个 Java 服务，不能执行前端构建。
- 构建机必须能直接 SSH 到前端机。压缩包由构建机直接传输；不要经操作机中转。
- Git 工作区只要有已跟踪文件的未提交修改就停止，避免把本地改动打进生产包。
- 不自动执行 `pnpm install`。

## 已验证的构建方式

默认的 `pnpm run build` 使用 Terser，曾在构建机触发 Worker OOM。部署脚本会复制 `vite.config.ts` 为临时配置，在 `build` 中加入 `minify: "esbuild"`，然后运行：

```bash
CONFIG=browser NODE_ENV=production NODE_OPTIONS=--max-old-space-size=16384 \
  pnpm exec vite build --config "$CONFIG_FILE"
```

临时配置必须在 `trap` 中清理，不能修改或提交受跟踪的 `vite.config.ts`。实测生产构建 9–13 分钟（随机型负载波动）。

## 部署

在具备 Bash 的操作机中，从本技能目录执行：

```bash
# 完整：拉代码 + 构建 + 打包 + 传输 + 替换 + 验证
bash scripts/deploy.sh

# 代码已经拉过
bash scripts/deploy.sh --skip-pull

# 复用构建机现有 dist，只打包和部署
bash scripts/deploy.sh --skip-pull --skip-build

# 用户已明确授权替换前端时，非交互执行
bash scripts/deploy.sh --yes
```

Windows 或 Codex Desktop 操作机可能没有 Bash。已验证做法：把 `scripts/deploy.sh` 用 `scp` 传到构建机 `/tmp/`，在构建机执行 `sed -i 's/\r$//' /tmp/deploy.sh` 去掉 CRLF，再 `bash /tmp/deploy.sh --yes`。不要让 PowerShell 直接展开远程 `$()` 表达式。

部署总耗时 10–15 分钟，外层 SSH 可能被 `Connection reset` 打断。构建任务会继续跑完，但编排脚本可能随之退出、跳过后续阶段。稳妥做法是用 `nohup bash /tmp/deploy.sh --yes > /tmp/fe-deploy.log 2>&1 &` 在构建机后台执行，之后 `tail /tmp/fe-deploy.log` 看阶段汇总；若 `webapp/dist` 已更新但未替换，直接补跑 `--skip-pull --skip-build` 即可（约 1 分钟）。

## 阶段

1. **拉取代码**：检查已跟踪文件是否干净，使用内联 credential helper 执行 `git pull --ff-only origin master`，打印当前提交。凭据不写入 Git 配置。
2. **生产构建**：使用上述临时 esbuild 配置；失败时输出构建日志末尾并停止。
3. **打包**：生成包含顶层 `dist/` 的 ZIP，报告文件数、大小和 SHA256。
4. **直传并校验**：构建机使用 `scp -O` 直接传到 `/usr/local/dist.zip`，两端 SHA256 必须一致。
5. **解压与替换**：先解压并确认 `dist/index.html`，再把旧目录改名为 `/usr/local/frontend.previous`，然后切到新目录。旧目录在切换发生错误时自动恢复。
6. **验证与提交回滚点**：首页及首页实际引用的一个 `/assets/*.js` 都必须返回 `200`。任何检查失败都会恢复旧目录；全部通过后删除 `.previous`。

生产切换会短暂影响静态文件读取。只有用户明确要求部署，或已传入 `--yes` 后，才能执行替换。

## 验证与回滚

- nginx 配置：`/etc/nginx/conf.d/frontend.conf`
- 根目录：`/usr/local/frontend`
- 监听端口：`3100`
- 成功标准：`http://127.0.0.1:3100/` 返回 `200`，并且首页引用的哈希 JS 返回 `200`
- 脚本在验证失败时自动从 `/usr/local/frontend.previous` 恢复。不要在服务验证前手工删除该目录。
- 该检查是静态部署冒烟测试，不覆盖登录后的业务功能。

## node_modules 缺失时

部署脚本不会自动安装依赖。`package.json`/`pnpm-lock.yaml` 有、`node_modules` 没有时，构建会报 `Rollup failed to resolve import "<pkg>"`，此时先与用户确认再补装。

只缺公共包时不需要隧道，`webapp/.npmrc` 的默认源是 `https://registry.npmmirror.com/`，直接补装缺失项（不改 lockfile）：

```bash
ssh root@192.168.60.71 "cd /home/jzjk/tsgz/kicdgp_server_deploy/webapp && \
  pnpm install --frozen-lockfile --prefer-offline"
```

实测例子：2026-12-02 新增 `sm-crypto-v2@2.0.2`，补装 37.6s（仅下载 4 个包），随后构建通过。

需要重装全部内部包（`@szkingdom.koca.*`）时，才需要从操作机建立到构建机的反向隧道，并使用构建机上的受保护 npm 配置文件：

```bash
ssh -f -N -R 18082:10.200.0.5:8081 root@192.168.60.71

ssh root@192.168.60.71 "cd /home/jzjk/tsgz/kicdgp_server_deploy/webapp && \
  NPM_CONFIG_USERCONFIG=/root/.npmrc-kicdgp pnpm install --frozen-lockfile \
  --config.@szkingdom.koca:registry=http://127.0.0.1:18082/repository/npm-hosted/ \
  --config.@szkingdom.koca.pro:registry=http://127.0.0.1:18082/repository/npm-hosted/ \
  --config.@szkingdom.koca.assets:registry=http://127.0.0.1:18082/repository/npm-hosted/ \
  --config.@szkingdom.koca.plugin:registry=http://127.0.0.1:18082/repository/npm-hosted/"
```

构建机配置文件为 `/root/.npmrc-kicdgp`，权限保持 `600`，不要输出令牌或提交该文件。

## 前后端一起部署时

- 顺序：先后端（含 `git pull`），再前端 `--skip-pull`，保证两者构建同一提交。master 在部署期间可能前移，分别拉取会出现前后端版本不一致。
- 前端构建约 10–13 分钟，期间可以并行让后端启动；但不要并行执行两个会 `git pull` 的部署，避免工作区与提交错位。

## 实测耗时

| 阶段 | 典型 |
|---|---|
| git pull | 2–11 s |
| 生产构建 | 9–13 min |
| 打包 dist | 12–21 s |
| 直传与哈希校验 | 15–21 s |
| 解压、切换与验证 | 26–43 s |
| 总计 | 约 11–14 min |

构建结束时出现大于 2000 kB 的 chunk 警告不代表失败。应以命令退出码、`dist/index.html`、传输哈希和 HTTP 检查为准。
