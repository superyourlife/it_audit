
## Tabs 属性

| 参数       | 说明     | 类型      | 可选值       | 默认值   |示例  |
|---------- |-------- |---------- |-------------  |-------- |---- |
| model-value / v-model  | 绑定值，选中选项卡的 name  | string/number   |  —  |  第一个选项卡的 name |✅    |
| type     | 风格类型   | string   | card/border-card/segement`v4.2.0` /page-card |     —    |✅    |
| closable  | 标签是否可关闭   | boolean   | — |  false  |✅    |
| addable  | 标签是否可增加   | boolean   | — |  false  |✅    |
| editable  | 标签是否同时可增加和关闭   | boolean   | — |  false  |✅    |
| tab-position  | 选项卡所在位置 | string   |  top/right/bottom/left  |  top |✅    |
| stretch  | 标签的宽度是否自撑开 | boolean   |  -  |  false |✅    |
| panes  | 页签数组，必填 | array   |  -  |  - |✅    |
| panekey  | pane的唯一key值，不可重复 | string   |  -  |  - |✅    |
| disabled  | 是否禁用 | boolean   |  -  |  false |✅    |
| height  | 页签高度 | string   |  -  |  null |✅    |
| before-leave | 切换标签之前的钩子，若返回 false 或者返回 Promise 且被 reject，则阻止切换。 | Function(activeName, oldActiveName) | — | — |✅    |

## Tabs 事件

| 事件名称 | 说明 | 回调参数 |示例  |
|---------- |-------- |---------- |---- |
| tab-click  | tab 被选中时触发 | `(pane: TabsPaneContext, ev: Event)` |✅    |
| tab-change  | `activeName`值改变时触发 | `(name: TabPanelName)` |✅    |
| tab-remove  | 点击 tab 移除按钮后触发  | `(name: TabPanelName)` |✅    |
| tab-add  | 点击 tabs 的新增按钮后触发  | — |✅    |
| edit  | 点击 tabs 的新增按钮或 tab 被关闭后触发  | `(paneName: TabPanelName \| undefined, action: 'remove' \| 'add')` |✅    |

## Tabs 插槽

| 插槽名 | 说明 |示例  |
|------ |----- |---- |
| Tab-pane的name属性 | Tab-pane 的内容 |✅    |

## panes参数

| 参数       | 说明     | 类型      | 可选值       | 默认值   |示例  |
|---------- |-------- |---------- |-------------  |-------- |----- |
| label     | 选项卡标题，必须   | string   | — |    —     |✅    |
| disabled | 是否禁用 | boolean | — | false |✅    |
| name      | 与选项卡绑定值 value 对应的标识符，表示选项卡别名，必须 | string/number | — | 该选项卡在选项卡列表中的顺序值，如第一个选项卡则为'1' |✅    |
| closable  | 标签是否可关闭   | boolean   | — |  false  |✅    |
| lazy  | 标签是否延迟渲染   | boolean   | — |  false  | ✅    |
| customRender  | 自定义pane渲染函数   | Function(pane)   | — |  -  |✅    |

## Tab-pane 插槽

| 插槽名 | 说明 |示例  |
|------ |----- |--- |
| - | Tab-pane 的内容 |--- |
| label | Tab-pane 的标题内容 |✅    |
