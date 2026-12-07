## 属性参数

| 参数                | 说明         | 类型           | 可选值                                                                                                       | 默认值                 |
|:------------------|:-----------|--------------|:----------------------------------------------------------------------------------------------------------|---------------------|
| in-time           | 输入值        | string/array | -                                                                                                         | ""                  |
| placement         | 选择面板出现位置       | string       | top/top-start/top-end/bottom/bottom-start/bottom-end/left/left-start/left-end/right/right-start/right-end | bottom-start             |
| size              | 显示尺寸       | string       | large/default/small                                                                                        | default                |
| type              | 选择框类型      | string       | daterange/datetimerange                                                                                   | datetimerange       |
| format            | 显示在输入框中的格式 | string       | -                                                                                                         | YYYY-MM-DD HH:mm:ss |
| value-format      | 绑定值的格式     | string       | -                                                                                                         | YYYY-MM-DD HH:mm:ss |
| range-separator   | 时间范围分隔符    | string       | -                                                                                                         | ~                   |
| start-placeholder | 前置提示信息     | string       | -                                                                                                         | 开始时间                |
| end-placeholder   | 后置提示信息     | string       | -                                                                                                         | 结束时间                |
| options           | 选项列表       | array        | -                                                                                                         | []                  |
| tooltip-effect           | Tooltip 主题，内置了 `dark / light` 两种 | string | dark / light | dark |
| tips | 提示信息 | string / object | 类型为对象时可配置tooltips 组件属性 | - |
| relate-time-props | 相对时间范围输入的属性 | object | 参考 select 组件 | - |
| absolute-time-props | 绝对时间范围输入的属性 | object | 参考 date 组件 | - |

## 事件

| 方法名 | 说明 | 参数 |
| ---- | ---- | ---- |
| time-changed | 用户确认选定的值时触发 | `{from: string, to: string}` |
