
## Popover 属性

| 属性                 | 说明                                                                                                                                                              | 类型            | 可选值                                                                                            | 默认值                                                 |
| ------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | --------------- | --------------------------------------------------------------------------------------------------------- | ------------------------------------------------------- |
| trigger                   | 触发方式 triggered                                                                                                                                             | string          | click/focus/hover/contextmenu                                                                             | click                                                   |
| title                     | 标题                                                                                                                                                            | string          | —                                                                                                         | —                                                       |
| effect                    | Tooltip 主题，Element Plus 内置了 dark / light 两种主题                                                                                                                        | string          | string                                                                                                    | dark                                                    |
| content                   | 显示的内容，也可以通过写入默认 `slot` 修改显示内容                                                                                                                  | string          | —                                                                                                         | —                                                       |
| width                     | 宽度  | string / number | —        | 最小宽度150px |
| placement                 | 出现位置                                                                                                                                                        | string          | top/top-start/top-end/bottom/bottom-start/bottom-end/left/left-start/left-end/right/right-start/right-end | bottom                                                  |
| disabled                  | Popover 是否可用                                                                                                                                              | boolean         | —                                                                                                         | false                                                   |
| visible / v-model:visible | Popover 是否显示                                                                                                                                               | Boolean         | —                                                                                                         | false                                                   |
| offset                    | 出现位置的偏移量                                                                                                                                                           | number          | —                                                                                                         | 0                                                       |
| transition                | 定义渐变动画                                                                                                                                             | string          | —                                                                                                         | el-fade-in-linear                                       |
| show-arrow                | 是否显示 Tooltip 箭头， 欲了解更多信息，请参考 [ElPopper](https://github.com/element-plus/element-plus/tree/dev/packages/components/popper) | boolean         | —                                                                                                         | true                                                    |
| popper-options            | [popper.js](https://popper.js.org/docs/v2/) 的参数                                                                                                               | object          |  详情参考 [popper.js](https://popper.js.org/docs/v2/)                                               | `{ boundariesElement: 'body', gpuAcceleration: false }` |
| popper-class              | 为 popper 添加类名                                                                                                                                            | string          | —                                                                                                         | —                                                       |
| show-after                | 延迟出现，单位毫秒                                                                                                                                      | number          | —                                                                                                         | 0                                                       |
| hide-after                | 延迟关闭，单位毫秒                                                                                                                                      | number          | —                                                                                                         | 200                                                     |
| auto-close                | Tooltip 出现后自动隐藏延时，单位毫秒，为 0 则不会自动隐藏                                                                                                                                  | number          | —                                                                                                         | 0                                                       |
| tabindex                  | Popover 组件的 [tabindex](https://developer.mozilla.org/en-US/docs/Web/HTML/Global_attributes/tabindex)                                                                      | number          | —                                                                                                         | —                                                       |
| teleported                | 是否将 popover 的下拉列表插入至 body 元素                                                                                                                       | boolean         | true / false                                                                                              | true                                                    |
| persistent                | 当 popover 组件长时间不触发且 `persistent` 属性设置为 `false` 时, popover 将会被删除                                                                                            | boolean         | —                                                                                                         | true                                                    |

## Popover 插槽

| 插槽名      | 说明                        |
| --------- | ---------------------------------- |
| —         | Popover 内嵌 HTML 文本            |
| reference | 触发 Popover 显示的 HTML 元素 |

## Events

| Event Name   | Description                                   | Parameters |
| ------------ | --------------------------------------------- | ---------- |
| show         | 显示时触发                  | —          |
| before-enter | 显示动画播放前触发 | —          |
| after-enter  | 显示动画播放完毕后触发    | —          |
| hide         | 隐藏时触发                  | —          |
| before-leave | 隐藏动画播放前触发  | —          |
| after-leave  | 隐藏动画播放完毕后触发     | —          |

## Expose

| 方法名 | 说明            | 参数 |
| ------ | --------------- | ---- |
| hide   | 手动关闭popover | -    |
