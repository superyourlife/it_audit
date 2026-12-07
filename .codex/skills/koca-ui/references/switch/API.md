## 属性

| 参数                  | 说明                                                                         | 类型                                | 可选值                  | 默认值  | 示例 |
| --------------------- | ---------------------------------------------------------------------------- | ----------------------------------- | ----------------------- | ------- | ---- |
| model-value / v-model | 绑定值，必须等于`active-value`或`inactive-value`，默认为`Boolean`类型        | boolean / string / number           | —                       | —       | ✅   |
| disabled              | 是否禁用                                                                     | boolean                             | —                       | false   | ✅   |
| loading               | 是否显示加载中                                                               | boolean                             | —                       | false   | ✅   |
| size                  | switch 的大小                                                                | string                              | large / default / small | default | ✅   |
| width                 | switch 的宽度                                                                | number                              | —                       | 40      | ❌   |
| inline-prompt         | 无论图标或文本是否显示在点内，只会呈现文本的第一个字符                       | boolean                             | —                       | false   | ✅   |
| active-icon           | switch 状态为 `on` 时所显示图标，设置此项会忽略 `active-text`                | string / Component                  | —                       | —       | ✅   |
| inactive-icon         | switch 状态为 `off` 时所显示图标，设置此项会忽略 `inactive-text`             | string / Component                  | —                       | —       | ✅   |
| active-text           | switch 打开时的文字描述                                                      | string                              | —                       | —       | ✅   |
| inactive-text         | switch 的状态为 `off` 时的文字描述                                           | string                              | —                       | —       | ✅   |
| active-value          | switch 状态为 `on` 时的值                                                    | boolean / string / number           | —                       | true    | ✅   |
| inactive-value        | switch 的状态为 `off` 时的值                                                 | boolean / string / number           | —                       | false   | ✅   |
| active-color          | switch 的值为 `on` 时的颜色                                                  | string                              | —                       | #409EFF | ✅   |
| inactive-color        | switch 的值为 `off` 的颜色                                                   | string                              | —                       | #C0CCDA | ✅   |
| name                  | switch 对应的 name 属性                                                      | string                              | —                       | —       | ❌   |
| validate-event        | 改变 switch 状态时是否触发表单的校验                                         | boolean                             | -                       | true    | ❌   |
| before-change         | switch 状态改变前的钩子， 返回 false 或者返回 Promise 且被 reject 则停止切换 | `() => Promise<boolean> \| boolean` | -                       | -       | ✅   |

## 事件

| 事件名称 | 说明                            | 回调参数        | 示例 |
| -------- | ------------------------------- | --------------- | ---- |
| change   | switch 状态发生变化时的回调函数 | val，新状态的值 | ❌   |

## 方法

| 方法名 | 说明               | 参数 | 示例 |
| ------ | ------------------ | ---- | ---- |
| focus  | 使 Switch 获取焦点 | -    | ❌   |
