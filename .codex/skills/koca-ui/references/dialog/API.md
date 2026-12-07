## Dialog 属性

| 参数                                      | 说明                                                         | 类型                                 | 可选值 | 默认值    |示例  |
| :---------------------------------------- | :----------------------------------------------------------- | ------------------------------------ | :----- | --------- | ------ |
| model-value / v-model                     | 是否显示 Dialog                                              | boolean                              | -      | false     |✅    |
| title                                     | Dialog 对话框 Dialog 的标题， 也可通过具名 slot （见下表）传入 | string                               | -      | -         |✅    |
| width                                     | Dialog 的宽度                                                | string,number                        | -      | 50%       |✅    |
| fullscreen                                | 是否为全屏 Dialog                                            | boolean                              | -      | false     |✅    |
| fullcontent                               | 是否铺满内容区域（特指 koca-template 容器元素`#KFRAME_CONTENT_CONTAINER` 内容区域）。此属性与会修改 fullscreen 和 modal 属性的默认值 | boolean                              | -      | false     |✅    |
| top                                       | Dialog CSS 中的 margin-top 值                                | string                               | -      | 15vh      |✅    |
| modal                                     | 是否需要遮罩层                                               | boolean                              | -      | true      |✅    |
| z-index                                   | 是否自定义 dialog 的 zIndex 层级(和其他组件一起使用时产生冲突可能需要用到) | number                               | -      | null      |✅    |
| append-to-body                            | Dialog 自身是否插入至 body 元素上。 嵌套的 Dialog 必须指定该属性并赋值为 true | boolean                              | -      | false     |✅    |
| lock-scroll                               | 是否在 Dialog 出现时将 body 滚动锁定                         | boolean                              | -      | true      |-  |
| custom-class<DeprecatedTag />             | 弹出框增加的样式名称                                         | string                               | -      | -         |-  |
| close-on-click-modal                      | 是否可以通过点击 modal 关闭 Dialog                           | boolean                              | -      | true     |✅    |
| close-on-press-escape                     | 是否可以通过按下 ESC 关闭 Dialog                             | boolean                              | -      | false     |✅    |
| show-close                                | 是否显示关闭按钮                                             | boolean                              | -      | true      |✅    |
| before-close                              | 关闭前的回调，会暂停 Dialog 的关闭                           | function(done)，done 用于关闭 Dialog | -      | -         |✅    |
| center                                    | 是否对头部和底部采用居中布局                                 | boolean                              | -      | false     |✅    |
| align-center                              | 是否水平垂直对齐对话框                                       | boolean                              | -      | false     |✅    |
| destroy-on-close                          | 关闭时销毁 Dialog 中的元素                                   | boolean                              | -      | false     |✅    |
| show-ok-btn                               | 是否显示 key 值为 ok 的确认按钮                              | boolean                              | -      | true      |✅    |
| show-cancel-btn                           | 是否显示 key 值为 cancel 的取消按钮                          | boolean                              | -      | true      |✅    |
| loading                                   | 弹框内容区域的 loading 状态                                  | boolean                              | -      | false     |✅    |
| ok-callback                               | 确认按钮回调函数                                             | function                             | -      | null      |✅    |
| cancel-callback                           | 取消按钮回调函数                                             | function                             | -      | null      |✅    |
| btns                                      | 其他按钮，可通过指定 key 值覆盖确认按钮和取消按钮的相关属性和方法,[Button 按钮组件](#/components/button) | string | -      | - |✅    |
| show-title                                | 是否展示标题                                                 | boolean                              | -      | true      |✅    |
| show-footer                               | 是否展示底部                                                 | boolean                              | -      | true      |✅    |
| draggable                                 | 是否可拖动                                                   | boolean                              | -      | false     |✅    |
| open-delay                                | Dialog 打开的延时时间，单位毫秒                              | number                               | -      | 0         |✅    |
| close-delay                               | Dialog 关闭的延时时间，单位毫秒                              | number                               | -      | 0         |✅    |
| partial<VersionTag>V5.0.0</VersionTag>    | 设置遮罩层为绝对定位，使其能够显示在内容区域                 | boolean                              | -      | false     |✅    |
| teleport<VersionTag>V5.1.0</VersionTag>   | 是否使用Vue提供的Teleport功能，将组件“传送”，默认关闭，传送到 `#KFRAME_CONTENT_CONTAINER` 元素下，**只有设置false才会关闭** | boolean | -      | false     |✅    |
| teleportTo<VersionTag>V5.1.0</VersionTag> | 配置 `teleport` 属性，自定义传送的位置                       | String\|HTMLElement                  | -       |✅    |

:::warning

`custom-class`已被**弃用**，之后将会被移除，请使用`class`

:::

## Dialog 方法

| 方法名      | 说明                       | 参数 |示例  |
| ----------- | -------------------------- | ---- |---- |
| showLoading | 手动展示内容区域的 loading | -    |✅    |
| hideLoading | 手动关闭内容区域的 loading | -    |✅    |

## Dialog 事件

| 方法名 | 说明                        | 参数 |示例  |
| :----- | :-------------------------- | --- |---- |
| open   | Dialog 打开的回调           | -    |✅    |
| opend  | Dialog 打开动画结束时的回调 | -    |✅    |
| close  | Dialog 关闭的回调           | -    |✅    |
| closed | Dialog 关闭动画结束时的回调 | -    |✅    |

## Dialog 插槽

| name                   | 说明                                                   |示例  |
| :--------------------- | :----------------------------------------------------- |---- |
| default                | Dialog 的内容                                          |✅    |
| header                 | 对话框标题的内容；会替换标题部分，但不会移除关闭按钮。 |✅    |
| title<DeprecatedTag /> | 与 header 作用相同 请使用 header                       |✅    |
| footer                 | Dialog 按钮操作区的内容                                |✅    |
