## TimePicker 属性

| 参数      | 说明          | 类型      | 可选值                           | 默认值  |示例|
|---------- |-------------- |---------- |--------------------------------  |-------- | ------ |
| model-value / v-model | 绑定值 | Date / number / string / Array  | — | — | ✅ |
| readonly | 完全只读 | boolean | — | false | ✅ |
| disabled | 禁用 | boolean | — | false | ✅ |
| editable | 文本框可输入 | boolean | — | true | ✅ |
| tips | 提示信息 | string / object | 类型为对象时可配置tooltips 组件属性 | - | ✅ |
| clearable | 是否显示清除按钮 | boolean | — | true | ✅ |
| size          | 输入框尺寸     | string          | large / default / small  | - | ✅ |
| placeholder | 非范围选择时的占位内容 | string | — | — | ✅ |
| start-placeholder | 范围选择时开始日期的占位内容 | string | — | — | ✅ |
| end-placeholder | 范围选择时结束日期的占位内容 | string | — | — | ✅ |
| arrow-control | 是否使用箭头进行时间选择 | boolean | — | false | ✅ |
| format | 显示在输入框中的格式 | string | 见[日期格式](#/zh-CN/component/date-picker#ri-qi-ge-shi) | YYYY-MM-DD HH:mm:ss | ✅ |
| popper-class | DateTimePicker 下拉框的类名 | string | — | — | ✅ |
| range-separator | 选择范围时的分隔符 | string | - | ~ | ✅ |
| default-value | 可选，选择器打开时默认显示的时间 | Date / [Date, Date] | - | — | ✅ |
| default-time | 选中日期后的默认具体时刻 | Date / 范围选择时：Date[] | 非范围选择时：Date 对象；范围选择时：数组，长度为 2，每项值为 Date 对象，第一项指定开始日期的时刻，第二项指定结束日期的时刻。不指定会使用时刻 `00:00:00` | — | ✅ |
| name | 原生属性 | string | — | — | ✅ |
| id | 等价于原生 input`id`属性 | string | — | — | ✅ |
| is-range | 是否为时间范围选择 | boolean | — | false | ✅ |
| prefix-icon | 自定义头部图标 | string\|Component | — | ✅ |
| clear-icon | 自定义清空图标 | string\|Component | — | ✅ |
| disabled-hours | 禁止选择部分小时选项 | function | — | — | ✅ |
| disabled-minutes | 禁止选择部分分钟选项 | Function(selectedHour) | — | — | ✅ |
| disabled-seconds | 禁止选择部分秒选项 | Function(selectedHour, selectedMinute) | — | — | ✅ |
| teleported | 是否将 popover 的下拉列表镜像至 body 元素 | boolean | — | true | ✅ |

## Events

| 事件名 | 说明 | 回调参数 | 示例 |
|---------|--------|---------| ------ |
| change | 用户确认选定的值时触发 | 组件绑定值 | ✅ |
| blur | 当 input 失去焦点时触发 | `(e: FocusEvent)` | ✅ |
| focus | 当 input 获得焦点时触发 | `(e: FocusEvent)` | ✅ |
| visible-change | 当 TimePicker 的下拉列表出现/消失时触发 | `(visibility: boolean)` | ✅ |

## Methods

| 方法名 | 说明 | 参数 | 示例 |
| ---- | ---- | ---- | ------ |
| focus | 使 input 获取焦点 | - | ✅ |
| blur | 使 input 失去焦点 | - | ✅ |
| handleOpen | 打开时间选择器弹窗 | - | ✅ |
| handleClose | 关闭时间选择器弹窗 | - | ✅ |