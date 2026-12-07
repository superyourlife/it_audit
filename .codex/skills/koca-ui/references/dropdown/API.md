

## Dropdown 属性

| 参数             | 说明                                                                                                    | 类型              | 可选值                                                  | 默认值                                                     |
|----------------|-------------------------------------------------------------------------------------------------------|-----------------|------------------------------------------------------|---------------------------------------------------------|
| type           | 菜单按钮类型，同 `Button` 组件一样，仅在 `split-button` 为 true 的情况下有效。                                               | string          | —                                                    | —                                                       |
| size           | 菜单尺寸，在 `split-button` 为 true 的情况下也对触发按钮生效。                                                            | string          | large / default / small                              | default                                                 |
| max-height     | 菜单最大高度                                                                                                | string / number | —                                                    | —                                                       |
| split-button   | 下拉触发元素呈现为按钮组                                                                                          | boolean         | —                                                    | false                                                   |
| disabled       | 是否禁用                                                                                                  | boolean         | —                                                    | false                                                   |
| placement      | 菜单弹出位置                                                                                                | string          | top/top-start/top-end/bottom/bottom-start/bottom-end | bottom                                                  |
| trigger        | 触发下拉的行为                                                                                               | string          | hover, click, contextmenu                            | hover                                                   |
| hide-on-click  | 是否在点击菜单项后隐藏菜单                                                                                         | boolean         | —                                                    | true                                                    |
| show-timeout   | 展开下拉菜单的延时（仅在 trigger 为 hover 时有效）                                                                     | number          | —                                                    | 250                                                     |
| hide-timeout   | 收起下拉菜单的延时（仅在 trigger 为 hover 时有效）                                                                     | number          | —                                                    | 150                                                     |
| tabindex       | Dropdown 组件的 [tabindex](https://developer.mozilla.org/en-US/docs/Web/HTML/Global_attributes/tabindex) | number          | —                                                    | 0                                                       |
| popper-class   | 自定义浮层类名                                                                                               | string          | —                                                    | —                                                       |
| popper-options | popper.js 参数                                                                                          | Object          | 参考 popper.js 文档                                      | `{ boundariesElement: 'body', gpuAcceleration: false }` |
| items          | 下拉菜单列表数据源，格式见item参数表                                                                                  | array           | -                                                    | -                                                       |
| value-key      | 指定value的key                                                                                           | string          | -                                                    | value                                                   |
| label-key      | 展示label的key                                                                                           | string          | -                                                    | label                                                   |
| disabled-key   | 获取单个选项禁用的key                                                                                          | string          | -                                                    | disabled                                                |
| role   | 下拉菜单的 ARIA 属性。 根据具体场景，您可能想要将此更改为“navigation” | string          | - | 'menu' |
| teleported | 是否将下拉列表插入至 body 元素 | string          | - | 'menu' |


## Dropdown 事件

| 事件名称           | 说明                                | 回调参数                 |
|----------------|-----------------------------------|----------------------|
| click          | `split-button` 为 true 时，点击左侧按钮的回调 | —                    |
| command        | 点击菜单项触发的事件回调                      | item 的指令value    |
| visible-change | 下拉框出现/隐藏时触发                       | 出现则为 true，隐藏则为 false |

## Dropdown 方法

| 方法名         | 说明     | 参数  |
|-------------|--------|-----|
| handleOpen  | 打开下拉菜单 | —   |
| handleClose | 关闭下拉菜单 | —   |

## item参数

| 名称       | 说明    | 类型                   | 可选值 | 默认值   |
|:---------|:------|----------------------|:----|-------|
| value  | 指令    | string/number/object | -   | -     |
| disabled | 禁用    | boolean              | -   | false |
| divided  | 显示分割线 | boolean              | -   | false |
| icon     | 图标类名  | string/Component     | -   | -     |
