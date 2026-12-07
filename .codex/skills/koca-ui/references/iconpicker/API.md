
## 属性参数

| 参数 | 说明 | 类型 | 可选值 | 默认值 |
|:----|:----|----|:----|----|
| model-value / v-model | 当前图标的类型 | string | - | - |
| page-size | 每页显示图标的个数 | number | - | 70 |
| disabled | 是否禁用状态 | boolean | - | false |
| clearable | 是否可清空文本框 | boolean | - | true |
| readonly | 是否只能通过选择面板去选择想要的图标 | boolean | - | false |
| paged | 是否开启分页 | boolean | - | true |
| icons | 图标列表 | array | - | kui-icons合集 |
| prop | form表单中时，绑定的model中的值 | string | - | - |
| svg-mode | 图标模式：默认为iconfont模式，设置为true则为svg，对应的icons列表需要根据实际情况传入。 | boolean | - | false |

## 事件

| 名称 | 说明 | 回调参数 |
|:---|:---|:---|
| select | 图标选中后触发 | 选中的图标名称 |