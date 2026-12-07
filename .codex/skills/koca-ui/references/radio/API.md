## Radio 属性

| 参数                                       | 说明                                 | 类型                      | 可选值                 | 默认值 | 示例  |
| ------------------------------------------ | ------------------------------------ | ------------------------- | ---------------------- | ------ |--- |
| model-value / v-model                      | 绑定值                               | string / number / boolean | —                      | —      |✅    |
| label                                      | Radio 的 label ，如果value没有值， label则作为value使用  | string / number / boolean | —     | —      |✅    |
| value                                      | Radio 的 value                      | string / number / boolean | —                      | —      |✅    |
| disabled                                   | 是否禁用                             | boolean                   | —                      | false  |✅    |
| border                                     | 是否显示边框                         | boolean                   | —                      | false  |✅    |
| size                                       | Radio 的尺寸，仅在 border 为真时有效 | string                    | large / default /small | —      |✅    |
| name                                       | 原生 name 属性                       | string                    | —                      | —      |❌    |
| show-label <VersionTag>V4.7.0</VersionTag> | 没有默认插槽时，是否显示 label       | boolean                   |  —                      |  true      |✅    |
| tips                                       | 提示信息                             | string                   |  —                    | —       |✅    |


## Radio 事件

| 事件名称 | 说明                   | 回调参数              |
| -------- | ---------------------- | --------------------- |
| change   | 绑定值变化时触发的事件 | 选中的 Radio label 值 |

## Radio 插槽

| 插槽名 | 说明           |
| ------ | -------------- |
| -      | 自定义默认内容 |

## Radio-group 属性

| 参数                  | 说明                                                       | 类型                      | 可选值                               | 默认值  |
| --------------------- | ---------------------------------------------------------- | ------------------------- | ------------------------------------ | ------- |
| model-value / v-model | 绑定值                                                     | string / number / boolean | —                                    | —       |
| options               | 选项列表数组                                               | array                     | —                                    | —       |
| value-key             | 指定 value 的 key                                          | string                    | —                                    | —       |
| label-key             | 展示 label 的 key                                          | string,array              | —                                    | —       |
| label-separator       | label 分隔符                                               | string                    | —                                    | —       |
| dict                  | 数据字典构造选项值                                         | string                    | —                                    | —       |
| size                  | 单选框组尺寸，仅对按钮形式的 Radio 或带有边框的 Radio 有效 | string                    | large / default /small               | —       |
| disabled              | 是否禁用                                                   | boolean                   | —                                    | false   |
| text-color            | 按钮形式的 Radio 激活时的文本颜色                          | string                    | —                                    | #ffffff |
| fill                  | 按钮形式的 Radio 激活时的填充色和边框色                    | string                    | —                                    | #409EFF |
| tips                  | 提示信息                                                   | string / object           | 类型为对象时可配置 tooltips 组件属性 | —       |
| loading               | 是否加载中                                                 | boolean                   | -                                    | false   |
| is-button             | 是否以按钮形式显示                                          | boolean                   | -                                    | true   |
| type                  | 按钮形式的 Radio 激活时的填充样式                            | string                   | - /  default-filled  / color-filled  | -          |
| border                | 是否显示边框                                               |boolean                    | -                                    | true |
| sex-preview           | 表单预览模式默认提供的数据展示                                | boolean                   | -                                    | false   |
| id                    | 原生 id 属性                                               | string                    | —                                    | —       |
| name                  | 原生 name 属性                                             | string                    | —                                    | —       |
| validate-event        | 输入时是否触发表单的校验                                     | boolean                   | —                                    | true   |
| aria-label            | 为屏幕阅读器准备的标签                                       | string                     | -                                   | - |

## Radio-group 事件

| 事件名称 | 说明                   | 回调参数              |
| -------- | ---------------------- | --------------------- |
| change   | 绑定值变化时触发的事件 | 选中的 Radio label 值 |

## Radio-group 插槽

| 插槽名 | 说明           | 子标签               |
| ------ | -------------- | -------------------- |
| -      | 自定义默认内容 | Radio / Radio-button |

## Radio-button 属性

| 参数     | 说明           | 类型            | 可选值 | 默认值 |
| -------- | -------------- | --------------- | ------ | ------ |
| label    | Radio 的 label ，如果value没有值，则 label作为value使用 | string / number | —      | —      |
| disabled | 是否禁用       | boolean         | —      | false  |
| name     | 原生 name 属性 | string          | —      | —      |
| value    | Radio 的 value | string / number | —      | —      |

## Radio-button 插槽

| 插槽名 | 说明         |
| ------ | ------------ |
| -      | 默认插槽内容 |
