---
name: metrics-custom
description: 必须用于自定义业务指标采集场景. 包含Counter/Gauge/Histogram/Summary四种指标类型的使用方法和代码示例. 适用于需要监控特定业务指标的开发场景.
---

## 指标注册器

`PrometheusMeterRegistry`已放入容器上下文,可直接注入使用:

```java
import io.micrometer.prometheus.PrometheusMeterRegistry;
import org.springframework.beans.factory.annotation.Autowired;

@Autowired
private PrometheusMeterRegistry registry;
```

## Counter: 只增不减的计数器

用于记录只会增加不会减少的指标,如请求总量、CPU使用时间等。只包含`inc()`方法:

```java
import io.prometheus.client.Counter;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.PostConstruct;

@RestController
@RequestMapping("test")
public class TestController {

    @Autowired
    private PrometheusMeterRegistry registry;

    private Counter counter;

    @PostConstruct
    private void init() {
        counter = Counter.build()
            .name("http_requests_total")   // 指标名称
            .labelNames("methodName")       // 维度label,可添加多个
            .help("Total requests.")        // 指标说明
            .register(registry.getPrometheusRegistry());
    }

    @GetMapping("counter")
    public String counter() {
        counter.labels("counter").inc();  // labels()为label name指定值,inc()计数+1
        return "success";
    }
}
```

## Gauge: 可增可减的计量器

用于反应应用当前状态,如内存使用、队列大小、线程数量等。包含`set()`、`inc()`、`dec()`方法:

```java
import io.prometheus.client.Gauge;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Queue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.Arrays;
import javax.annotation.PostConstruct;

@Autowired
private PrometheusMeterRegistry registry;

private Gauge gauge;
private final Queue<String> messageQueue = new LinkedBlockingQueue<>();

@PostConstruct
private void init() {
    gauge = Gauge.build()
        .name("queue_memory_used")
        .labelNames("queueName")
        .help("Queue memory used")
        .register(registry.getPrometheusRegistry());
}

// 消息入队时记录队列容量
public void pushMessages(String[] messages) {
    Arrays.stream(messages).forEach(message -> messageQueue.offer(message));
    gauge.labels("testQueue").set(messageQueue.size());
}

// 消息出队时更新队列容量
public String popMessages() {
    String message = messageQueue.poll();
    gauge.labels("testQueue").set(messageQueue.size());
    return message;
}
```

## Histogram: 自带buckets区间的分布统计

用于在指定分布范围内记录大小或事件发生的次数。客户端简单分桶计数,服务端基于有限数据估算分位数:

```java
import io.prometheus.client.Histogram;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import javax.annotation.PostConstruct;

@Autowired
private PrometheusMeterRegistry registry;

private Histogram histogram;
private Histogram.Timer histogramTimer;

@PostConstruct
private void init() {
    histogram = Histogram.build()
        .name("io_latency_seconds_histogram")
        .labelNames("operationName")
        .help("IO latency in seconds.")
        .buckets(0.005, 0.01, 0.025, 0.05, 0.075, 0.1, 0.25, 0.5, 0.75, 1, 2.5, 5, 7.5, 10)
        .register(registry.getPrometheusRegistry());
}

public void doIo() {
    histogramTimer = histogram.labels("someOperation").startTimer();
    try {
        TimeUnit.MILLISECONDS.sleep(new Random().nextInt(1000));
    } catch (InterruptedException e) {
        e.printStackTrace();
    }
    histogramTimer.observeDuration();  // 记录耗时
}
```

## Summary: 精确分位数的分布统计

与Histogram相似,但分位数在客户端直接计算,更精确,查询性能更好:

```java
import io.prometheus.client.Summary;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import javax.annotation.PostConstruct;

@Autowired
private PrometheusMeterRegistry registry;

private Summary summary;
private Summary.Timer summaryTimer;

@PostConstruct
private void init() {
    summary = Summary.build()
        .name("io_latency_seconds_summary")
        .labelNames("IO latency in seconds.")
        .help("IO latency in seconds.")
        .quantile(0.5, 0.05)   // 中位数,允许误差±0.05
        .quantile(0.9, 0.01)   // 九分位数,允许误差±0.01
        .register(registry.getPrometheusRegistry());
}

public void doIo() {
    summaryTimer = summary.labels("someOperation").startTimer();
    try {
        TimeUnit.MILLISECONDS.sleep(new Random().nextInt(1000));
    } catch (InterruptedException e) {
        e.printStackTrace();
    }
    summaryTimer.observeDuration();
}
```

## Histogram vs Summary

| 特性 | Histogram | Summary |
|-----|-----------|---------|
| 分位数计算 | 服务端估算 | 客户端精确计算 |
| 查询性能 | 消耗更多资源 | 性能更好 |
| 灵活性 | 可通过PromQL计算任意分位数 | 只能查询预定义的分位数 |
| 适用场景 | 需要灵活查询分位数 | 需要精确分位数且固定 |
