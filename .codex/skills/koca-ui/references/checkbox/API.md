## Checkbox 属性

| 参数 | 说明 | 类型 | 可选值 | 默认值 | 示例 |
|:----|:----|----|:----|----|----|
| model-value / v-model | 绑定值 | string / number / boolean | - | - |✅    |
| label | 选中状态的值，只有在绑定对象类型为 array 时有效。 如果没有 value， label则作为value使用 | string / number / boolean / object | - | - |✅    |
| true-label | 选中时的值 | string / number | - | - |❌   |
| false-label | 选中时的值 | string / number | - | - |❌   |
| true-value | 选中时的值 | string / number | - | - |✅    |
| false-value | 未选中时的值 | string / number | - | - |✅    |
| value | 选中状态的值，只有在绑定对象类型为 array 时有效。 | string / number / boolean / object  | - | - |✅    |
| size | Checkbox 的尺寸 | string | large / default / small | - |✅    |
| disabled | 是否禁用 | boolean | - | false |✅    |
| border | 是否显示边框 | boolean | - | false |✅    |
| name | 原生 name 属性 | string | - | - |❌   |
| checked | 当前是否勾选 | boolean | - | false |✅    |
| indeterminate | 设置 indeterminate 状态，只负责样式控制 | boolean | - | false |✅    |
| validate-event | 输入时是否触发表单的校验 | boolean | - | true | ❌ |
| label-clickable | 是否允许通过点击 label 来选中复选框 | boolean | - | true |✅    |
| tips | 提示信息 | string | - | - |✅    |
| tabindex | 输入框的 tabindex | number | - | - | ❌   |
| id | input id | string | - | - | ❌  |

## Checkbox 事件

| 名称 | 说明 | 回调参数 |
|:---|:---|:---|
| change | 组件绑定值改变时触发 | 更新后的值 |

## Checkbox 插槽

| 插槽名 | 说明 |
|:---|:---|
| - | 自定义默认内容 |

## Checkbox-Group 属性

| 参数 | 说明 | 类型 | 可选值 | 默认值 |
|:----|:----|----|:----|----|
| model-value / v-model | 绑定值 | array | - | [] |
| size | 显示尺寸 | string | large / default / small | - |
| disabled | 是否禁用 | boolean | true/false | false |
| min | 可被勾选的 checkbox 的最小数量 | number | - | 0 |
| max | 可被勾选的 checkbox 的最大数量 | number | - | 99 |
| label | 为屏幕阅读器准备的标签 | string | - | - |
| aria-label | 为屏幕阅读器准备的标签 | string | - | - |
| dict | 数据字典构造选项值 | string | — | — |
| is-button | 是否是单选按钮组 | boolean | true/false | false |
| text-color | 按钮形式的 checkbox 激活时的文本颜色 | string | - | #FFFFFF |
| fill | 当按钮为活跃状态时的边框和背景颜色 | string | - | #409EFF |
| options | 选项列表 | array | - | null |
| value-key| 指定value的key | string | - | value |
| label-key | 展示label的key | string,array | - | label |
| disabled-key | 获取单个选项禁用的key | string | - | disabled |
| label-separator | label分隔符 | string | - | '-' |
| wrap | 选项是否换行展示 | boolean | - | false |
| validate-event | 输入时是否触发表单的校验 | boolean | - | true |
| tips | 提示信息 | string | - | - |
| is-tag <VersionTag>V4.2.0</VersionTag> | 是否是标签多选组 | boolean | - | false |
| check-all <VersionTag>V4.2.0</VersionTag> | 是否显示全选框 | boolean | - | false |
| check-all-value <VersionTag>V4.2.0</VersionTag> | 全选值 |   | - |  |
| collapse-tags <VersionTag>V4.2.0</VersionTag> | 是否收起tags | boolean  | - |  |
| max-collapse-tags <VersionTag>V4.2.0</VersionTag>| 超过最大收起tags的值 | number  | - | 1 |
| collapse-tags-tooltips <VersionTag>V4.2.0</VersionTag> | 收起的tags以tooltips形式展示 | boolean | - |  |

## Checkbox-Group 事件

| 名称 | 说明 | 回调参数 |
|:---|:---|:---|
| change | 组件绑定值改变时触发 | 更新后的值 |

## Checkbox-Group 插槽

| 插槽名 | 说明 | 子标签 |
|:---|:---|:---|
| - | 自定义默认内容 | Checkbox / Checkbox-button |

## Checkbox-Button 属性

| 参数 | 说明 | 类型 | 可选值 | 默认值 |
|:----|:----|----|:----|----|
| label | 选中状态的值，只有在绑定对象类型为 array 时有效。 如果没有 value， label则作为value使用。 | string / number / boolean / object | - | - |
| value | 选中状态的值，只有在绑定对象类型为 array 时有效。 | string / number / boolean / object | - | - |
| true-value | 选中时的值 | string / number | - | - |
| false-value | 未选中时的值 | string / number | - | - |
| true-label | 选中时的值 | string / number | - | - |
| false-label | 选中时的值 | string / number | - | - |
| disabled | 是否禁用 | boolean | true/false | false |
| name | 原生 name 属性 | string | - | - |
| checked | 当前是否勾选 | boolean | - | false |

## Checkbox-Button 插槽

| 插槽名 | 说明 |
|:---|:---|
| - | 自定义默认内容 |
