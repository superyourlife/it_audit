### 公共属性参数

| 参数                       | 说明                         | 类型                                                             | 默认值 |
| -------------------------- | ---------------------------- | ---------------------------------------------------------------- | ------ |
| type                       | 文本类型                     | `'primary' \| 'secondary' \| 'success' \| 'danger' \| 'warning'` | -      |
| bold                       | 粗体                         | `boolean`                                                        | false  |
| mark                       | 添加标记样式                 | `boolean\|{color: string}`                                       | false  |
| underline                  | 下划线样式                   | `boolean`                                                        | false  |
| delete                     | 删除线样式                   | `boolean`                                                        | false  |
| code                       | 代码块样式                   | `boolean`                                                        | false  |
| disabled                   | 禁用状态                     | `boolean`                                                        | false  |
| editable                   | 开启可编辑功能               | `boolean`                                                        | false  |
| editing<b> (v-model)</b>   | 是否在编辑状态               | `boolean`                                                        | -      |
| default-editing            | 默认的编辑状态               | `boolean`                                                        | false  |
| edit-text<b> (v-model)</b> | 是否在编辑状态               | `string`                                                         | -      |
| copyable                   | 开启复制功能                 | `boolean`                                                        | -      |
| copy-text                  | 复制的文字                   | `string`                                                         | -      |
| ellipsis                   | 自动溢出省略，具体参数配置看EllipsisConfig | `boolean \|EllipsisConfig`                            | false     |
| edit-tooltip-props         | 编辑按钮问题提示配置           | `object`                                                        | false     |
| copy-tooltip-props         | 拷贝按钮问题提示配置           | `object`                                                        | false     |

### 公共事件

|事件名|描述|类型|
|-----|----|----|
|edit-start|开始编辑|`() => void`|
|change|编辑内容变化|`(text: string) => void`|
|edit-end|编辑结束|`() => void`|
|copy|复制|`(text: string) => void`|
|ellipsis|省略变化事件|`(isEllipsis: boolean) => void`|
|expand|展开收起事件|`(expanded: boolean) => void`|

### 公共插槽

|插槽名|描述|参数|
|-----|----|----|
|expand-node|自定义展开和折叠按钮|`expanded: boolean`|
|copy-icon|自定义复制按钮图标|`copied: boolean`|
|copy-tooltip|自定义复制按钮的tooltip内容|`copied: boolean`|

### KuiP属性

|参数名|描述|参数|默认值|
|-----|----|----|----|
|blockquote|长引用|boolean|false|
|spacing|段落的的行高，长文本(大于5行)的时候推荐使用默认行高，短文本(小于等于3行)推荐使用 `close` 紧密的行高。|`'default' \| 'close'`|`'default'`|

### EllipsisConfig

|参数名|描述|参数|默认值|
|-----|----|----|----|
|rows|显示省略的行数|`number`|`1`|
|expandable|是否支持展开/折叠|`boolean`|`false`|
|ellipsisStr|省略号|`string`|`'string'`|
|suffix|后缀|`string`|-|
|showTooltip|配置省略时的弹出框|`boolean \| { props: Record<string, any> }`|`false`|
|css|是否使用 CSS 省略（此模式暂不支持展开、自定义省略号和后缀）|`boolean`|`false`|