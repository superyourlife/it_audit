---
name: koca-backend-offline-deploy
description: 在 192.168.60.71 上离线构建 KOCA 后端模块（默认 koca-server-situation）并部署到 192.168.72.113，逐阶段打印耗时。仅在用户要求打包、更新或替换后端 jar 时使用。
metadata:
  short-description: 离线打包并部署 KOCA 后端 jar
---

# KOCA 后端离线构建部署

在构建机上用**已固化的 Maven 本地仓库**离线打包，再传到部署机替换 jar 并重启。每个阶段都会打印耗时，最后输出汇总表。

## 拓扑

| 角色 | 主机 | 路径 |
|---|---|---|
| 构建机 | `root@192.168.60.71` | 仓库 `/home/jzjk/tsgz/kicdgp_server_deploy`，模块 `webapi/koca-server-situation` |
| 部署机 | `tsgz@192.168.72.113` | `/home/tsgz/moudle/koca-server-situation`（注意是 `moudle`）|

## 一次性环境（已就绪，不用重复搭建）

| 项 | 值 |
|---|---|
| JDK | OpenJDK 17（构建机 `/usr/bin/java`） |
| Maven | `/home/jzjk/tsgz/tools/apache-maven-3.9.9` |
| settings | `/home/jzjk/tsgz/.m2/settings.xml`（权限 600，含私服凭据） |
| 本地仓库 | `/home/jzjk/tsgz/.m2/repository`（约 288MB，已固化） |
| 依赖路由 | 公共依赖 → 阿里云；`com.szkingdom.*` → 公司 Nexus（经隧道） |

`settings.xml` 里的 Nexus 地址是 `http://127.0.0.1:18082/repository/public`，指向操作机建立的反向隧道：

```bash
ssh -f -N -R 18082:10.200.0.5:8081 root@192.168.60.71
```

**日常离线构建不需要这条隧道**，只有 pom 新增依赖时才需要。

## 部署

在操作机上，从本 skill 目录执行：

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

阶段输出示例：

```text
── 2/5 离线构建 ─────────────────────────────────
[INFO] BUILD SUCCESS
✔ 2/5 离线构建 完成：26.3s
```

## 阶段说明

1. **拉取代码** — `git pull --ff-only origin master`，凭据 `luojiacheng` / `luojiacheng` 通过内联 credential helper 传入，不写入 git config。
2. **离线构建** — `mvn -o -B -s /home/jzjk/tsgz/.m2/settings.xml clean package -DskipTests`。加 `-o` 强制离线，任何未缓存依赖都会立即失败（这是刻意的，避免悄悄走网络）。
3. **校验构建产物** — 确认 `target/koca-server-situation-1.0-SNAPSHOT.jar` 存在并输出 sha256。
4. **传输 jar** — 从构建机直接 `scp` 到部署机临时文件 `.koca-server-situation-1.0-SNAPSHOT.jar.new`，两端 sha256 比对；220MB 实测 5–55 s（随网络波动）。
5. **备份替换** — 先 `cp -p` 旧 jar 到 `back/<jar>.<YYYYmmddHHMMSS>`，再 `mv` 新 jar 就位，最后只保留最近 5 个备份。
6. **重启服务** — `./restart.sh`（stop → sleep 3 → start），随后最多等 600 秒（300×2s）直到 `8098` 监听。部署机内存紧张时实测启动需 4–8 分钟，不要按 90/300 秒判断失败。
7. **验证服务** — 检查进程存在，且 `http://127.0.0.1:8098/it-situation` 返回 200/301/302/401/403。

## pom 新增依赖时（需要联网一次）

```bash
# 1. 操作机开隧道
ssh -f -N -R 18082:10.200.0.5:8081 root@192.168.60.71

# 2. 构建机上去掉 -o 构建一次，把新依赖落进本地仓库
export PATH=/home/jzjk/tsgz/tools/apache-maven-3.9.9/bin:$PATH
cd /home/jzjk/tsgz/kicdgp_server_deploy/webapi/koca-server-situation
mvn -B -s /home/jzjk/tsgz/.m2/settings.xml clean package -DskipTests

# 3. 确认离线构建仍可用
mvn -o -B -s /home/jzjk/tsgz/.m2/settings.xml clean package -DskipTests
```

## 授权与回滚

- 替换 jar 并 `restart.sh` 会让服务不可用约 4–8 分钟（内存紧张时更久）；除用户已明确授权或传 `--yes` 外，脚本会先确认。
- 备份目录只保留最近 5 个；超过时按修改时间删除最旧的。
- 回滚：`cp back/<备份文件> koca-server-situation-1.0-SNAPSHOT.jar && ./restart.sh`。
- `settings.xml` 含明文私服凭据，权限必须保持 `600`，不要提交到仓库。

## 操作机与执行方式

- 操作机可能是 Windows（没有本地 Bash）。已验证做法：`scp scripts/deploy.sh root@192.168.60.71:/tmp/`，在构建机上 `sed -i 's/\r$//' /tmp/deploy.sh` 去掉 CRLF，再 `bash /tmp/deploy.sh --yes`。
- 部署耗时 3–20 分钟，外层 SSH 可能被 `Connection reset` 打断。用 `nohup bash /tmp/deploy.sh --yes > /tmp/be-deploy.log 2>&1 &` 在构建机后台运行，之后 `tail /tmp/be-deploy.log` 汇总结果；连接断开不会影响任务。
- 不要用 PowerShell 拼复杂的远程命令串（`$()`、引号、`|` 会被本机解析），把逻辑写进脚本文件再执行。
- 若 `git pull` 报 `fatal: Cannot fast-forward to multiple branches`，一般是同一仓库上有并发 fetch/pull（另一会话或残留脚本）。等几秒手工 `git pull --ff-only origin master` 成功后，用 `--skip-pull` 继续构建部署即可。

## 端口等待超时但服务其实正常

- 脚本报 `端口 8098 在 600s 内未监听` 时，先看 `log/info.<date>.log`：出现 `Root WebApplicationContext: initialization completed in ~77s`、`ProcessEngine default created`、`KocaSituationApplication` 启动横幅后继续等待。
- 部署机内存 11G 且同时运行 8091–8099 多个 Java 服务，冷启动实测 4–8 分钟属正常；只有进程消失或日志出现异常栈才需要回滚。
- 判定就绪以 `8098` 监听 + `http://127.0.0.1:8098/it-situation` 返回 302 为准。

## 前后端一起部署时

- 先跑后端（含 `git pull`），再用 `--skip-pull` 跑前端，确保前后端构建同一提交。master 在部署期间可能前移，两次分别拉取会导致前后端版本不一致（曾出现后端构建 `ff0f64ee`、前端已到 `8098389f` 的情况）。

## 已知耗时（实测）

| 阶段 | 典型 |
|---|---|
| git pull | 1–30 s |
| 离线构建 | 70–180 s（首次在线拉依赖为 10–11 min） |
| 传输 jar（220MB） | 5–55 s |
| 备份替换 | 5–6 s |
| 重启 + 等待端口 | 4–8 min（脚本最多等 600 s） |
| 验证 | ~1 s |
