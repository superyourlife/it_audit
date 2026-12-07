## 属性参数

| 参数 | 说明 | 类型 | 可选值 | 默认值 |
|:----|:----|----|:----|----|
| model-value / v-model | 绑定值 | string / number / boolean | - | - |
| size | 显示尺寸 | string | large / default /small |  |
| type | 输入框类型 | string | text,textarea和其他原生input的type值 | text |
| width | 输入框宽度 | number | - | 170 |
| disabled | 是否禁用 | boolean | true/false | false |
| placeholder | 文字提示 | string | - | - |
| maxlength | 原生属性，最大输入长度 | number | - | - |
| minlength | 原生属性，最小输入长度 | number | - | - |
| show-word-limit | 是否显示输入字数统计 | boolean | - | false |
| clearable | 是否显示清除按钮，只有当`type`不是 textarea时生效 | boolean | true/false | false |
| show-password | 是否显示切换密码图标 | boolean | true/false | false |
| align | 输入框内容对齐方式 | string | left/center/right | left |
| parser | 指定从格式化器输入中提取的值。(仅当`type`是"text"时才起作用) | `(value: string) => string` | - | - |
| prefix | 输入框前置文本 | string | - | - |
| suffix | 输入框后置文本 | string | - | - |
| prefix-icon | 输入框前置图标 | string | - | - |
| suffix-icon | 输入框后置图标 | string | - | - |
| rows        | 输入框行数，仅 type 为 'textarea' 时有效 | number | - | 2    |
| auto-width        | 自适应输入内容的长度 | boolean | - | false    |
| autosize | 自适应内容高度，只对 type="textarea" 有效，可传入对象 | boolean / object | - | false |
| autocomplete | 原生`autocomplete`属性 | string | on, off | off |
| name | 等价于原生input `name`属性 | string | - | - |
| max | 原生 max 属性，设置最大值 | number | - | - |
| min | 原生属性，设置最小值 | number | - | - |
| step | 原生属性，设置输入字段的合法数字间隔 | number | - | - |
| resize | 控制是否能被用户缩放 | string | 'none' \| 'both' \| 'horizontal' \| 'vertical' | - |
| autofocus | 原生属性，自动获取焦点 | boolean | - | false |
| label | 等价于原生 input `aria-label`属性 | string | - | - |
| form | 原生属性 | string | - | - |
| readonly | 原生属性，是否只读 | boolean | - | false |
| tabindex | 输入框的tabindex | string | - | - |
| validate-event | 输入时是否触发表单的校验 | boolean | - | true |
| prop | form表单中时，绑定的model中的值 | string | - | - |
| prepend | 输入框前缀 | object  | 1.当前缀为一个控件时，数据格式{ mold: 控件类型，input, click, change, ...[`kui-prop` 的Json数据描述](#/components/prop)}）2.当前缀为文本时，`{text: "http://"}` | null |
| append | 输入框后缀 | object | 同prepend | null |
| tips | 提示信息  | string / object | 类型为对象时可配置tooltips 组件属性 | - |
| chchar-unit | 中文字节计算单位 | number | - | 1 |
| input-style | input 元素或 textarea 元素的 style | string / object | - | `{}` |
| show-tooltip | 输入框文本过长是否显示文字提示 | boolean | - | false |
| tooltip-max-width | 输入框文本过长时显示的文字提示的最大宽度，需要配合`showTooltip`使用| string | - | 100% |
| split-digit-num<VersionTag>5.0.1</VersionTag> | 输入框数字文本按指定位数分隔显示，常用于输入银行卡号、手机号等场景 | number | - | 0 |
| split-digit-char<VersionTag>5.0.1</VersionTag> | 输入框数字文本分隔拼接字符 | string | - | ' ' |
| variant<VersionTag>5.0.1</VersionTag>         | form 外观| string | default/fill/underlined                       | 'default'      |
| tooltip-props<VersionTag>6.2.0</VersionTag>   | tooltip弹出框属性值配置 | object | -                  | {}   |


## 事件

| 名称 | 说明 | 类型 |
|:---|:---|:---|
| blur | 在 Input 失去焦点时触发 | `(value: string \| number, event: FocusEvent) => void` |
| focus | 在 Input 获得焦点时触发 | `(value: string \| number, event: FocusEvent) => void` |
| input | 在 Input 值改变时触发 | `(value: string \| number) => void` |
| clear | 在点击由 `clearable` 属性生成的清空按钮时触发 | `() => void` |
| change | 仅当`modelValue`改变时，当输入框失去焦点或用户按Enter时触发 | `(value: string \| number) => void` |