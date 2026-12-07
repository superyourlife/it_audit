
## 属性

| 参数          | 说明            | 类型            | 可选值                 | 默认值   |
|------------- |---------------- |---------------- |---------------------- |-------- |
| value | 标记点的数字 | `string \| number` | — | `''` |
| max | 最大值，超过最大值会显示 `{max}+`。 只有当 value 是数字类型时才会工作。 | number | — | `99` |
| is-dot | 是否显示为点，不展示数值,为true是显示为点,设置slot时有效 | boolean | — | `false` |
| type | 常用状态，用来设置标记点的颜色 | string | `'primary' \| 'success' \| 'warning' \| 'danger' \| 'info'` | `'danger'` |
| text | 当没有默认插槽时，当做状态标记显示的文本 | string | — | — |
| hidden | 隐藏标记点 | boolean | true/false | `false` |
