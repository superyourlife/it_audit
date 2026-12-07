---
name: shutdown-hook
description: Spring关闭钩子的多种实现方式，用于在服务停止时执行任务清理工作。按优先级从高到低执行。
---

## 概述

解决停机时其他线程（如定时任务）被中断、任务未执行完成的问题。通过增加关闭钩子，在关闭时检测正在运行的任务，进行继续执行或清理工作。

## 方法一：监听 ContextClosedEvent（优先级最高）

```java
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.stereotype.Component;
import com.szkingdom.koca.core.util.LogUtils;

@Component
public class CloseEventDemo implements ApplicationListener<ContextClosedEvent> {

    @Override
    public void onApplicationEvent(ContextClosedEvent event) {
        LogUtils.info("######################## TestCloseEvent start");
        // 业务处理逻辑
        LogUtils.info("######################## TestCloseEvent end");
    }
}
```

**特点：** 优先级最高，会在关闭流程中最先执行

## 方法二：实现 SmartLifecycle 接口

```java
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;
import com.szkingdom.koca.core.util.LogUtils;

@Component
public class LifecycleHookDemo implements SmartLifecycle {

    private volatile boolean running = false;

    @Override
    public void start() {
        running = true;
        LogUtils.info("#####应用启动/重启后执行初始化...");
    }

    @Override
    public void stop() {
        running = false;
        LogUtils.info("#######应用停止/重启前执行清理...");
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    // 设置phase值控制执行顺序（启动时由小到大，关闭时由大到小）
    @Override
    public int getPhase() {
        return SmartLifecycle.DEFAULT_PHASE;
    }
}
```

**特点：** 执行顺序在 `ContextClosedEvent` 之后，可通过 `getPhase()` 控制顺序

## 方法三：使用 @PreDestroy 注解

```java
import javax.annotation.PreDestroy;
import org.springframework.stereotype.Component;
import com.szkingdom.koca.core.util.LogUtils;

@Component
public class PreDestroyDemo {

    @PreDestroy
    public void destroy() {
        LogUtils.info("######################## PreDestroyDemo destroy");
    }
}
```

**特点：** 执行顺序在 `SmartLifecycle` 之后

## 方法四：注册 ShutdownHandler

```java
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.event.ApplicationPreparedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;
import com.szkingdom.koca.core.util.LogUtils;

@Component
public class ShutdownHandlerDemo implements ApplicationListener<ApplicationPreparedEvent> {

    @Override
    public void onApplicationEvent(ApplicationPreparedEvent event) {
        // 注册至Spring的ShutdownHandlers
        SpringApplication.getShutdownHandlers().add(new ShutdownHandler());
    }

    private static class ShutdownHandler implements Runnable {
        @Override
        public void run() {
            LogUtils.info("############ShutdownHandlerDemo.ShutdownHandler.run()");
        }
    }
}
```

**特点：** 执行顺序最后

## 方法五：注册JVM关闭钩子

```java
import org.springframework.boot.context.event.ApplicationPreparedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;
import com.szkingdom.koca.core.util.LogUtils;

@Component
public class JavaShutdownHookDemo implements ApplicationListener<ApplicationPreparedEvent>, Runnable {

    @Override
    public void onApplicationEvent(ApplicationPreparedEvent event) {
        // 向JVM注册shutdownHook
        Runtime.getRuntime().addShutdownHook(new Thread(this, "JavaShutdownHookDemo"));
    }

    @Override
    public void run() {
        LogUtils.info("######################## JavaShutdownHookDemo start");
    }
}
```

**特点：** 多个shutdownHook并行执行，调用顺序按先进后出

## 执行优先级总结

1. `ContextClosedEvent` 监听（最高）
2. `SmartLifecycle` 接口
3. `@PreDestroy` 注解
4. `ShutdownHandler` 注册
5. JVM `shutdownHook`（与上述并行）
