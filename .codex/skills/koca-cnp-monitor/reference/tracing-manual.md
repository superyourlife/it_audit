---
name: tracing-manual
description: 必须用于特殊代码段的手动链路埋点. 包含@NewSpan方法级埋点、Tracer代码级埋点、异步方法埋点、线程池埋点. 适用于需要对特定方法或代码段进行链路追踪的场景.
---

## 方法级手动埋点

使用`@NewSpan`注解,可通过`name`属性指定span名称:

```java
import org.springframework.cloud.sleuth.annotation.NewSpan;

@NewSpan(name = "newSpan")
public void doSomething() {
    // perform logic
}
```

## 代码级手动埋点

使用`Tracer`工具手动创建、开启和关闭span:

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.sleuth.Tracer;
import org.springframework.cloud.sleuth.Span;

@Autowired
private Tracer tracer;

public void doSomething() {
    // ...
    Span newSpan = this.tracer.nextSpan().name("newSpan");
    try (Tracer.SpanInScope ws = this.tracer.withSpanInScope(newSpan.start())) {
        // perform logic
    } finally {
        newSpan.finish();  // 记得关闭span
    }
    // ...
}
```

## 异步方法手动埋点

`spring-cloud-sleuth`默认支持`@Async`注解的异步方法链路传递,使用`@SpanName`自定义span名称:

```java
import org.springframework.scheduling.annotation.Async;
import org.springframework.cloud.sleuth.annotation.SpanName;

@Async
@SpanName("newSpan")
public void doSomething() {
    // perform logic
}
```

## 线程池手动埋点

### 使用默认Executor

Spring Cloud Sleuth预置了包装好的`Executor`:

```java
import java.util.concurrent.Executor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.sleuth.annotation.SpanName;

@Autowired
private Executor executor;

@Override
public void doSomethingAsync() {
    executor.execute(new AsyncTask());
}

@SpanName("newSpan")
public class AsyncTask implements Runnable {
    @Override
    public void run() {
        // perform logic
    }
}
```

### 自定义线程池包装

使用`LazyTraceExecutor`包装自定义线程池:

```java
import java.util.concurrent.Executor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurerSupport;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.cloud.sleuth.instrument.async.LazyTraceExecutor;

@Configuration
public class CustomExecutorConfig extends AsyncConfigurerSupport {

    @Autowired
    private BeanFactory beanFactory;

    @Override
    @Bean
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(7);
        executor.setMaxPoolSize(42);
        executor.setQueueCapacity(11);
        executor.setThreadNamePrefix("MyExecutor-");
        executor.initialize();

        return new LazyTraceExecutor(this.beanFactory, executor);
    }
}
```

## 注意事项

- 使用`Tracer`手动埋点时,必须确保在finally块中关闭span,否则会导致链路不完整
- 线程池必须使用`LazyTraceExecutor`包装,否则无法传递链路上下文
- `@NewSpan`注解只能用于public方法
