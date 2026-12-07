
## 属性

| 参数               | 说明                                                     | 类型              | 可选值      | 默认值 |
|--------------------|----------------------------------------------------------|-------------------|-------------|--------|
|  append-to | 指示 Tooltip 的内容将附加在哪一个网页元素上 | `CSS 选择器 | HTMLElement` | - | #el-popper-container-[randomValue] |
|  effect        |  Tooltip 主题，内置了 `dark / light` 两种  | String            | dark/light | dark  |
|  content        |  显示的内容，也可以通过 `slot#content` 传入 DOM  | String            | — | — |
|  raw-content    |  `content` 中的内容是否作为 HTML 字符串处理  | boolean            | — | false |
|  placement        |  Tooltip 的出现位置  | String           |  top/top-start/top-end/bottom/bottom-start/bottom-end/left/left-start/left-end/right/right-start/right-end |  bottom |
|  model-value / v-model |  状态是否可见  | Boolean           | — |  false |
|  disabled       |  Tooltip 是否可用  | Boolean           | — |  false |
|  offset        |  出现位置的偏移量  | Number           | — |  0 |
|  transition     |  定义渐变动画      | String             | — | el-fade-in-linear |
|  visible-arrow   |  是否显示 Tooltip 箭头，更多参数可见[Vue-popper](https://github.com/element-component/vue-popper) | Boolean | — | true |
|  popper-options        | [popper.js](https://popper.js.org/documentation.html) 的参数 | Object            | 参考 [popper.js](https://popper.js.org/documentation.html) 文档 | `{ boundariesElement: 'body', gpuAcceleration: false }` |
| show-after | 延迟出现，单位毫秒 | Number | — | 0 |
| show-arrow | tooltip 的内容是否有箭头 | boolean | true / false | true |
| hide-after | 延迟关闭，单位毫秒 | Number | — | 0 |
| auto-close | Tooltip 出现后自动隐藏延时，单位毫秒，为 0 则不会自动隐藏 | number | — | 0 |
| manual | 手动控制模式，设置为 true 后，mouseenter 和 mouseleave 事件将不会生效 | Boolean | — | false |
| popper-class | 为 Tooltip 的 popper 添加类名 | String | — | — |
| enterable | 鼠标是否可进入到 tooltip 中 | Boolean | — | true |
| virtual-ref | 代表 tooltip 所要附加的参照元素 | HTMLElement | — | - |
| virtual-triggering | 指示是否启用虚拟触发器 | boolean | — | false |
| trigger-keys | 当鼠标点击或者聚焦在触发元素上时， 可以定义一组键盘按键并且通过它们来控制 Tooltip 的显示 | Array | — | `['Enter','Space']` |
| teleported | 是否使用 teleport。设置成 `true`则会被追加到 `append-to` 的位置 | boolean | true / false | true |
| trigger | 如何触发（展示） Tooltip | string | hover / click / focus / contextmenu | hover |
| tabindex   | Tooltip 组件的 [tabindex](https://developer.mozilla.org/en-US/docs/Web/HTML/Global_attributes/tabindex) | number | — | 0 |

## 插槽

| 插槽名 | 说明 |
| :--- | :--- |
| - | Tooltip 触发 & 引用的元素 |
| content | 自定义内容 |
