## 线型进度条

直线形样式，一般在线型上下左右显示进度和状态，包括文字、图标。

```vue preview
<template>
  <div>
    <kui-progress :percentage="30"></kui-progress>
    <br />
    <kui-progress :percentage="50"></kui-progress>
    <br />
    <kui-progress :percentage="70" status="exception"></kui-progress>
    <br />
    <kui-progress :percentage="100" status="success"></kui-progress>
    <br />
    <kui-progress
      :format="
        (per) => {
          per === 100 ? '满' : '';
        }
      "
      :percentage="60"
    ></kui-progress>
  </div>
</template>
```

## 圆形进度条

圆形样式，一般在圆型中间显示进度和状态，包括文字、图标；多用于需要强调进度百分比的情况。

```vue preview
<template>
  <div class="progress-dome">
    <kui-progress type="circle" :percentage="75"></kui-progress
    >&nbsp;&nbsp;&nbsp;
    <kui-progress
      type="circle"
      :percentage="75"
      status="exception"
    ></kui-progress
    >&nbsp;&nbsp;&nbsp;
    <kui-progress
      type="circle"
      :percentage="100"
      status="success"
    ></kui-progress>
  </div>
</template>
<!-- <style> -->
```
