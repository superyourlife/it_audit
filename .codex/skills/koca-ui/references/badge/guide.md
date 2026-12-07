## 圆点徽标

没有特定数量，弱化视觉强度。用于提醒内容，功能，状态或动态更新。

```vue preview
<template>
  <div>
    <kui-badge type="error" :is-dot="true">
      <div
        style="width:26px;height:26px;background-color:#D8D8D8;border-radius:2px;"
      ></div>
    </kui-badge>
    <kui-badge type="error" :is-dot="true" :value="10">
      <span slot><i class="kui-icon-bell"></i></span>
    </kui-badge>
    <kui-badge type="error" :is-dot="true">
      <span>圆点微标</span>
    </kui-badge>
  </div>
</template>
<style scoped>
.kui-badge {
  margin-right: 40px;
}
</style>
```

## 数字徽标

有具体的数量，或强调具体的数量。最大值根据场景通常显示为 99+或 999+。

```vue preview
<template>
  <div>
    <kui-badge type="error" :max="99" :value="9">
      <div
        style="width:26px;height:26px;background-color:#D8D8D8;border-radius:2px;"
      ></div>
    </kui-badge>
    <kui-badge type="error" :max="99" :value="99">
      <div
        style="width:26px;height:26px;background-color:#D8D8D8;border-radius:2px;"
      ></div>
    </kui-badge>
    <kui-badge type="error" :max="99" :value="199">
      <div
        style="width:26px;height:26px;background-color:#D8D8D8;border-radius:2px;"
      ></div>
    </kui-badge>
    <kui-badge type="error" :max="999" :value="1000">
      <div
        style="width:26px;height:26px;background-color:#D8D8D8;border-radius:2px;"
      ></div>
    </kui-badge>
  </div>
</template>
<style scoped>
.kui-badge {
  margin-right: 40px;
}
</style>
```

## 文字徽标

展示具体的提示文案，吸引或强调用户注意，文案简单易懂，尽量少于 4 个字（如 HOT、NEW 等）

```vue preview
<template>
  <div>
    <kui-badge type="error" value="new">
      <div
        style="width:26px;height:26px;background-color:#D8D8D8;border-radius:2px;"
      ></div>
    </kui-badge>
    <kui-badge type="error" value="top">
      <div
        style="width:26px;height:26px;background-color:#D8D8D8;border-radius:2px;"
      ></div>
    </kui-badge>
  </div>
</template>
<style scoped>
.kui-badge {
  margin-right: 40px;
}
</style>
```

## 自定义徽标

通常内容为图标、或自定义图案，通常用于展示用户权益、折扣、促销，出现在头像、ID 周围（如删除、时间小图标等）。

```vue preview
<template>
  <div>
    <kui-badge type="error" value="×">
      <div
        style="width:26px;height:26px;background-color:#D8D8D8;border-radius:2px;"
      ></div>
    </kui-badge>
  </div>
</template>
<style scoped>
.kui-badge {
  margin-right: 40px;
}
</style>
```
