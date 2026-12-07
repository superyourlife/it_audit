---
name: rpa-flow-execution
description: KOCA RPA 流程调用，涵盖 RpaFlowExecutor 使用、FlowModel 创建、回调设置、参数配置。
---

## 流程调用

### 注入 RpaFlowExecutor

```java
import com.szkingdom.koca.rpa.RpaFlowExecutor;
import org.springframework.beans.factory.annotation.Autowired;

@Autowired
RpaFlowExecutor rpaFlowExecutor;
```

### RpaFlowExecutor 接口

```java
import com.szkingdom.koca.rpa.RpaFlowExecutor;
import com.szkingdom.koca.rpa.model.FlowModel;
import com.szkingdom.koca.rpa.model.RpaFlowResponse;

/**
 * 执行某个流程的方法
 * @param flowModel 流程类入参，调用时需传的参数见构造方法
 *                  可选择传入 group+flowName 或者直接设置 flowId
 *                  group：根据流程所在的目录，按顺序填入路径
 *                  回调是非必填项
 * @return 携带流程类对象的结果返回
 */
RpaFlowResponse executeFlow(FlowModel flowModel);
```

### 创建 FlowModel

#### 方式一：通过目录 + 流程名

如果在**"流程演示"**目录下的**"演示1"**目录中，有一个流程名叫**"测试流程"**：

```java
import com.szkingdom.koca.rpa.model.FlowModel;

// group 参数为流程所在目录路径
FlowModel flowModel = new FlowModel(new String[]{"流程演示", "演示1"}, "测试流程");
```

#### 方式二：通过 FlowId

```java
import com.szkingdom.koca.rpa.model.FlowModel;

FlowModel flowModel = new FlowModel("234ABDFBABD346CDAB23423JKLGAAAFA");
```

以上两种方式任选其一。

### 设置回调

流程执行需要时间，调用执行接口后流程是异步执行。可在 `FlowModel` 中设置执行成功或失败的回调，模块内组件定时查询已调用流程的执行状态，并根据状态进行回调。

#### 回调接口

```java
import com.szkingdom.koca.rpa.callback.FlowSuccessCallback;
import com.szkingdom.koca.rpa.callback.FlowFailCallback;
import com.szkingdom.koca.rpa.model.FlowModel;
import com.szkingdom.koca.rpa.model.KRpaFlowObject;
import java.util.List;

/**
 * 执行成功回调
 */
public interface FlowSuccessCallback {
    /**
     * 执行
     * @param flowModel 流程对象
     * @param krpaFlowObjects 包含了节点执行状态和节点日志的集合
     */
    void execute(FlowModel flowModel, List<KRpaFlowObject> krpaFlowObjects);
}

/**
 * 执行失败回调
 */
public interface FlowFailCallback {
    /**
     * 执行
     * @param flowModel 流程对象
     * @param krpaFlowObjects 包含了节点执行状态和节点日志的集合
     */
    void execute(FlowModel flowModel, List<KRpaFlowObject> krpaFlowObjects);
}
```

#### 使用预置回调

通过 `CallBackConstants` 获取 KOCA 提供的回调实现：

```java
import com.szkingdom.koca.rpa.callback.CallBackConstants;
import com.szkingdom.koca.rpa.model.FlowModel;

FlowModel flowModel = new FlowModel(new String[]{"流程演示", "演示1"}, "测试流程");
flowModel.setSuccessCallback(CallBackConstants.BASE_SUCCESS_CALLBACK);
flowModel.setFlowFailCallback(CallBackConstants.BASE_FAIL_CALLBACK);
```

预置回调包括：
- 默认成功回调
- 默认失败回调
- 失败后停止流程
- 重做流程
- 重做节点
- 跳过节点

### 设置执行代理

```java
flowModel.setAgentIp("127.0.0.1");
```

### 设置流程参数

```java
import java.util.HashMap;
import java.util.Map;

Map<String, Object> flowParam = new HashMap<>();
flowParam.put("省份", "广东");
flowParam.put("市区", "深圳");
flowParam.put("类型", "招标");
flowParam.put("时间", "近一年");

flowModel.setFlowParam(flowParam);
```

### 设置节点参数

数字 key 是节点序号，开始节点为 0，以此类推：

```java
import java.util.HashMap;
import java.util.Map;

Map<String, Object> objectMap1 = new HashMap<>();
Map<String, Object> objectMap2 = new HashMap<>();
objectMap1.put("姓名", "张三2");
objectMap1.put("年龄", "12");
objectMap2.put("姓名", "李四2");
objectMap2.put("年龄", "123");

Map<Integer, Map<String, Object>> objectParam = new HashMap<>();
objectParam.put(1, objectMap1);
objectParam.put(2, objectMap2);

flowModel.setFlowObjectParam(objectParam);
```

### 设置组件参数

```java
import java.util.HashMap;
import java.util.Map;

Map<Integer, Object[]> vclParam = new HashMap<>();
vclParam.put(1, new Object[]{"张三", "213"});
vclParam.put(2, new Object[]{"李四", "1233"});

flowModel.setVclParam(vclParam);
```

### FlowModel 属性说明

| 属性 | 说明 |
|------|------|
| `execId` | 执行 ID，流程执行后返回的唯一标识，用于区分执行的流程 |
| `state` | 执行状态：-1 正在执行；0 手动停止；1 执行成功；2 执行超时；3 节点异常。在回调方法中此值会被设置，其他时候默认为 -1 |

### 完整调用示例

```java
import com.szkingdom.koca.rpa.RpaFlowExecutor;
import com.szkingdom.koca.rpa.callback.CallBackConstants;
import com.szkingdom.koca.rpa.model.FlowModel;
import com.szkingdom.koca.rpa.model.RpaFlowResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class RpaService {

    @Autowired
    private RpaFlowExecutor rpaFlowExecutor;

    public void executeRpaFlow() {
        // 创建 FlowModel
        FlowModel flowModel = new FlowModel(new String[]{"流程演示", "演示1"}, "测试流程");

        // 设置回调
        flowModel.setSuccessCallback(CallBackConstants.BASE_SUCCESS_CALLBACK);
        flowModel.setFlowFailCallback(CallBackConstants.BASE_FAIL_CALLBACK);

        // 设置流程参数
        Map<String, Object> flowParam = new HashMap<>();
        flowParam.put("省份", "广东");
        flowModel.setFlowParam(flowParam);

        // 设置代理
        flowModel.setAgentIp("127.0.0.1");

        // 执行流程
        RpaFlowResponse response = rpaFlowExecutor.executeFlow(flowModel);
    }
}
```
