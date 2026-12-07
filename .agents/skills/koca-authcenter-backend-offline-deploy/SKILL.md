---
name: koca-authcenter-backend-offline-deploy
description: 在 192.168.60.71 上离线构建 koca-authcenter 并部署到 192.168.72.113，逐阶段打印耗时。仅在用户要求打包、更新或替换 koca-authcenter jar 时使用。
metadata:
  short-description: 离线打包并部署 koca-authcenter
---

# KOCA AuthCenter 后端离线构建部署

在构建机上用**已固化的 Maven 本地仓库**离线打包 `koca-authcenter`，再传到部署机备份、替换 jar、重启并验证健康状态。每个阶段都会打印耗时，最后输出汇总表。

## 拓扑

| 角色 | 主机 | 路径 |
|---|---|---|
| 构建机 | `root@192.168.60.71` | 仓库 `/home/jzjk/tsgz/kicdgp_server_deploy`，模块 `webapi/koca-authcenter` |
| 部署机 | `tsgz@192.168.72.113` | `/home/tsgz/moudle/koca-authcenter`（注意是 `moudle`） |

部署机通常不能从当前电脑直连，脚本沿用现有方式：先从操作机 SSH 到构建机，再由构建机 SSH 到部署机。执行前必须保证这条链路可用。

## AuthCenter 运行参数

| 项 | 值 |
|---|---|
| jar | `koca-authcenter-7.0.1.jar` |
| 端口 | `8091` |
| context path | `/` |
| 健康检查 | `http://127.0.0.1:8091/management/health`，期望 HTTP 200 |
| 启动/停止 | 部署目录下的 `start.sh` / `stop.sh`，重启执行 `restart.sh` |
| JVM | `-Xms512m -Xmx512m -XX:+UseG1GC` |
| 日志 | 标准输出 `nohup.out`；业务日志 `log/info.YYYY-MM-DD.log`、`log/error.YYYY-MM-DD.log` |
| 启动耗时 | 实测约 86 秒，脚本最多等待 180 秒 |

## 一次性环境（已就绪，不用重复搭建）

| 项 | 值 |
|---|---|
| JDK | OpenJDK 17（构建机 `/usr/bin/java`） |
| Maven | `/home/jzjk/tsgz/tools/apache-maven-3.9.9` |
| settings | `/home/jzjk/tsgz/.m2/settings.xml`（权限 600，含私服凭据） |
| 本地仓库 | `/home/jzjk/tsgz/.m2/repository`（已固化） |
| Git 分支 | `master` |

`settings.xml` 里的 Nexus 地址是 `http://127.0.0.1:18082/repository/public`，指向操作机建立的反向隧道：

```bash
ssh -f -N -R 18082:10.200.0.5:8081 root@192.168.60.71
```

**日常离线构建不需要这条隧道**，只有 pom 新增依赖时才需要。

## 部署

从本 skill 目录执行：

```bash
# 完整：拉代码 + 离线构建 + 传输 + 备份替换 + 重启 + 验证
bash scripts/deploy.sh

# 代码已拉过
bash scripts/deploy.sh --skip-pull

# 复用构建机 target 里已有的 jar（只做传输/替换/重启）
bash scripts/deploy.sh --skip-pull --skip-build

# 只构建不部署（安全地验证编译）
bash scripts/deploy.sh --skip-deploy

# 非交互（用户已授权替换并重启）
bash scripts/deploy.sh --yes
```

Windows/Codex 环境没有可用 Bash 时，使用 PowerShell 包装脚本。它会把 `deploy.sh` 上传到构建机 `/tmp` 执行，结束后自动删除临时文件：

```powershell
# 完整部署
powershell -ExecutionPolicy Bypass -File scripts\deploy.ps1

# 复用已有 jar，只部署
powershell -ExecutionPolicy Bypass -File scripts\deploy.ps1 -SkipPull -SkipBuild -Yes

# 只构建不部署
powershell -ExecutionPolicy Bypass -File scripts\deploy.ps1 -SkipDeploy
```

如果构建机访问 HTTP Git 远端需要账号，显式传入环境变量，不要把密码写进脚本或提交到仓库：

```bash
GIT_USER=你的账号 GIT_PASS=你的密码 bash scripts/deploy.sh
```

```powershell
powershell -ExecutionPolicy Bypass -File scripts\deploy.ps1 -GitUser 你的账号 -GitPass 你的密码
```

凭据只用于当次命令，不要写入脚本、Git config 或提交记录。

## 阶段说明

1. **拉取代码** — `git pull --ff-only origin master`。设置 `GIT_USER` / `GIT_PASS` 时使用临时 credential helper，否则依赖构建机现有 Git 凭据配置。
2. **离线构建** — `mvn -o -B -s /home/jzjk/tsgz/.m2/settings.xml clean package -DskipTests`。`-o` 强制离线，任何未缓存依赖都会立即失败。
3. **校验构建产物** — 确认 `target/koca-authcenter-7.0.1.jar` 存在并输出 sha256。
4. **传输 jar** — 从构建机直接 `scp` 到部署机临时文件 `.koca-authcenter-7.0.1.jar.new`，两端 sha256 比对。
5. **备份替换** — 创建 `back/`，先备份旧 jar 为 `back/koca-authcenter-7.0.1.jar.YYYYmmddHHMMSS`，再移动新 jar 就位，最后只保留最近 5 个备份。
6. **重启服务** — 执行 `./restart.sh`（stop → sleep 3 → start），随后最多等 180 秒直到健康检查返回 HTTP 200。
7. **验证服务** — 检查进程、端口、健康检查，并输出最新 `nohup.out` 末尾日志。

## pom 新增依赖时（需要联网一次）

```bash
# 1. 操作机开隧道
ssh -f -N -R 18082:10.200.0.5:8081 root@192.168.60.71

# 2. 构建机上去掉 -o 构建一次，把新依赖落进本地仓库
export PATH=/home/jzjk/tsgz/tools/apache-maven-3.9.9/bin:$PATH
cd /home/jzjk/tsgz/kicdgp_server_deploy/webapi/koca-authcenter
mvn -B -s /home/jzjk/tsgz/.m2/settings.xml clean package -DskipTests

# 3. 确认离线构建仍可用
mvn -o -B -s /home/jzjk/tsgz/.m2/settings.xml clean package -DskipTests
```

## 授权与回滚

- 替换 jar 并重启会中断认证中心约 90–120 秒；除用户已明确授权或传 `--yes` 外，脚本会先确认。
- 认证中心影响登录、SSO、令牌同步和依赖它的业务系统；部署前应确认可接受停机窗口。
- 备份目录只保留最近 5 个；超过时按修改时间删除最旧的。
- 回滚：从 `back/` 选择需要恢复的备份，复制为 `koca-authcenter-7.0.1.jar`，然后执行 `./restart.sh` 并复查 `/management/health`。
- 不要在脚本、skill 文档或 Git 配置中保存明文密码。

## 已知耗时（实测）

| 阶段 | 典型 |
|---|---|
| git pull | 1–3 s |
| 离线构建 | 预计 20–40 s；首次在线拉依赖可能 10 分钟以上 |
| 传输 jar（约 203 MB） | 约 3 s |
| 备份替换 | 约 2 s |
| 重启 + 健康检查 | 约 90–120 s |