## Slider 属性

| 参数 | 说明 | 类型 | 可选值 | 默认值 |
|:----|:----|----|:----|----|
| model-value / v-model | 绑定值 | number | - | 0 |
| min | 最小值 | number | - | 0 |
| max | 最大值 | number | - | 100 |
| disabled | 是否禁用 | boolean | true/false | false |
| step | 步长 | number | - | 1 |
| show-input | 是否显示输入框，仅在非范围选择时有效 | boolean | - | false |
| show-input-controls | 在显示输入框的情况下，是否显示输入框的控制按钮 | boolean | - | true |
| input-size | 输入框的尺寸 | string | large / default / small | small |
| show-stops | 是否显示间断点 | boolean | - | false |
| show-tooltip | 是否显示 tooltip | boolean | - | true |
| format-tooltip | 格式化 tooltip message | function(value) | - | - |
| range | 是否为范围选择 | boolean | - | false |
| vertical | 是否竖向模式 | boolean | - | false |
| height | Slider 高度，竖向模式时必填 | string,number | - | - |
| debounce | 输入时的去抖延迟，毫秒，仅在show-input等于true时有效 | number | - | 300 |
| tooltip-class | tooltip 的自定义类名 | string | - | - |·
| marks | 标记， key 的类型必须为 number 且取值在闭区间 [min, max] 内，每个标记可以单独设置样式 | object | - | - |
| append | 滑块的后缀，用法参照kui-prop组件，也可用来展示text信息 | object | - | {} |
| label | 屏幕阅读器标签 | string | - | - |
| range-start-label | 当 `range` 为true时，屏幕阅读器标签开始的标记 | string | - | - |
| range-end-label | 当 `range` 为true时，屏幕阅读器标签开始的标记 | string | - | - |
| format-value-text | 显示屏幕阅读器的 `aria-valuenow` 属性的格式 | function(value) | - | - |
| placement | Tooltip 出现的位置 | string | top/top-start/top-end/bottom/bottom-start/bottom-end/left/left-start/left-end/right/right-start/right-end | top |
| validate-event | 输入时是否触发表单的校验 | boolean | - | true |
| tips | 提示信息  | string / object | 类型为对象时可配置tooltips 组件属性 | - |

## Slider 事件

| 事件名 | 说明 | 参数 |
|:----|:----|----|
| change | 值改变时触发（使用鼠标拖曳时，只在松开鼠标后触发） | val，新状态的值 |
| input | 数据改变时触发（使用鼠标拖曳时，活动过程实时触发） | val，改变后的值 |
