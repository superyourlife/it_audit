## 属性参数

| 参数 | 说明 | 类型 | 可选值 | 默认值 |
|:----|:----|----|:----|----|
| model-value / v-model | 计数器绑定值 | number | - | 0 |
| min | 设置计数器允许的最小值 | number | - | -Infinity |
| max | 设置计数器允许的最大值 | number | - | Infinity |
| disabled | 是否禁用计数器 | boolean | - | false |
| size | 计数器尺寸 | string | large / default / small | default |
| width | 计数器宽度 | number | - | - |
| controls | 是否使用控制按钮 | boolean | - |  true |
| controls-position | 控制按钮位置  | string | right | - |
| name | 等价于原生 input name 属性 | string | - | - |
| readonly | 原生`readonly`属性，是否只读 | boolean | - | false |
| placeholder | 输入框默认 placeholder | string | - | - |
| step | 计数器步长 | number | - | 1 |
| step-strictly | 是否只能输入 step 的倍数 | boolean | - | false |
| precision | 数值精度 | number | - | - |
| prop | form表单中时，绑定的model中的值 | string | - | - |
| label | 输入框关联的label文字 | string | — | — |
| tips | 提示信息 | string / object | 类型为对象时可配置tooltips 组件属性 | - |
| value-on-clear | 当输入框被清空时显示的值 | string / number / null | min / max | - |
| validate-event | 输入时是否触发表单的校验 | boolean | - | true |
| textAlign<VersionTag>5.0.1</VersionTag> | 文本框输入对齐方向 | string | left / center / right | center |

## 事件

| 名称 | 说明 | 回调参数 |
|:---|:---|:---|
| change | 组件绑定值改变时触发 | 组件绑定值,被修改值 |
| blur | 在 Input 失去焦点时触发 | (value, event) |
| focus | 在 Input 获得焦点时触发 | (value, event) |
