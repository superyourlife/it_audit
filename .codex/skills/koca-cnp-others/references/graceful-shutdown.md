---
name: graceful-shutdown
description: KOCA平台优雅停机配置，解决停机时流量丢失、注册中心状态同步问题。必须使用kill -15命令关停服务。
---

## 背景

优雅停机用于避免服务在停机过程中请求丢失，包括：
- 停机过程中继续有请求进来
- 正在运行中的任务被强制中断

## 问题一：停机时流量打到被停机服务

使用Spring原生配置解决：

```yaml
server:
  shutdown: graceful                    # 开启优雅停止容器

spring:
  lifecycle:
    timeout-per-shutdown-phase: 30s     # 优雅关闭最长等待时间，默认30s
```

**使用效果：**
- 已经到达服务的请求会继续处理
- 后续请求该停机实例的请求会直接拒绝
- 达到配置的最大时间，即使还有未处理完成的请求，也会直接关闭容器

## 问题二：注册中心状态同步间隔导致流量打到停机实例

KOCA提供注册中心状态等待配置：

```yaml
koca:
  cloud:
    registry:
      graceful-shutdown-wait: 3         # 优雅停机注册中心状态等待时间，单位秒
```

**依赖引入：**

```xml
<dependency>
    <groupId>com.szkingdom.koca.cloud</groupId>
    <artifactId>koca-cloud-registry-api-discovery-core</artifactId>
</dependency>
```

**使用效果：**
- 关停服务时，KOCA注册中心客户端会先将实例状态设置为DOWN或直接删除
- 在等待时间内还可以接收处理请求
- KGMS同步注册中心状态后不会转发到停机实例
- 到达配置时间后继续后续停机流程

## 重要提示

**必须使用 `kill -15` 命令关停服务**，`kill -9` 会强制终止进程，无法执行优雅停机流程。
