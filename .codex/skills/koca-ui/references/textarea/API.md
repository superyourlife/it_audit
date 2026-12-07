## 属性参数

| 参数 | 说明 | 类型 | 可选值 | 默认值 |
|:----|:----|----|:----|----|
| model-value / v-model | 绑定值 | string / number | - | - |
| prop | form表单中时，绑定的model中的值 | string | - | - |
| width | 输入框宽度 | number | - | - |
| disabled | 是否禁用 | boolean | true/false | false |
| placeholder | 文字提示 | string | - | - |
| maxlength | 最大输入长度 | number | - | - |
| rows | 输入框行数 | number | - | 2 |
| name | 等价于原生 input`name`属性 | string | - | - |
| readonly | 原生 `readonly` 属性，是否只读 | boolean | - | false |
| show-word-limit | 是否显示输入字数统计 | boolean | - | true |
| resize | 控制是否能被用户拉伸 | string | 'none' | 'both' | 'horizontal' | 'vertical' | 'none' |
| form | 原生属性 | string | - | - |
| validate-event | 输入时是否触发表单的校验 | boolean | - | true |
| autosize | textarea 高度是否自适应。 可以接受一个对象，比如: `{ minRows: 2, maxRows: 6 }` | boolean | true/false | false |
| input-style | input 元素或 textarea 元素的 style | `string` / `object` | - | `{}` |
| tabindex | 输入框的 tabindex | `string` / `number` | - | - |
| show-zoom-in<VersionTag>V7.0.0</VersionTag>   | 是否显示放大图标   | boolean | -   | false   |
| textarea-suffix-outside<VersionTag>V7.0.0</VersionTag>   | 文本后缀外置   | boolean | -   | false   |

## 事件

| 名称 | 说明 | 回调参数 |
|:---|:---|:---|
| change | 组件绑定值改变时触发 | (value, oldVal) |
| blur | 在 Input 失去焦点时触发 | (value, event) |
| focus | 在 Input 获得焦点时触发 | (value, event) |
| keyup | 键盘输入时，keyup触发 | (value, event) |