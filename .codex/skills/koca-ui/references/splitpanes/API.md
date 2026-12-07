## Splitpanes 属性

| 属性               | 说明                       | 类型    | 可选值 | 默认值 |
| ------------------ | -------------------------- | ------- | ------ | ------ |
| horizontal         | 面板分割方向               | Boolean | -      | false  |
| push-other-panes   |                            | boolean | -      | true   |
| dbl-click-splitter | 双击分割线是否最大化面板   | Boolean |        | true   |
| rtl                | 从右至左                   | Boolean |        | false  |
| first-splitter     | 是否展示第一个面板的分割线 | Boolean |        | false  |
| collapsable     | 是否可折叠 | Boolean |        | false  |

## pane 属性

| 属性               | 说明                       | 类型    | 可选值 | 默认值 |
| ------------------ | -------------------------- | ------- | ------ | ------ |
| size         | 当前分割面板所占比例               | string | -      | -  |
| min-size   |   当前分割面板所占最小比例                          | string | -      | -   |
| max-size | 当前分割面板所占最大比例   | string |        | -   |
| collapsable     | 是否可折叠 | Boolean |        | false  |

## Splitpanes 事件

| 方法名         | 说明           | 参数           |
| :------------- | :------------- | :------------- |
| ready          | 组件渲染完成   | sizes          |
| resize         | 分割线拖动时   | sizes          |
| resized        | 分割线拖动停止 | sizes          |
| pane-click     | 面板点击       | 当前面板 size  |
| pane-maximize  |                | 返回最大面板数 |
| pane-add       | 新增面板       | (index, sizes) |
| pane-remove    | 新增面板       | (pane, sizes)  |
| splitter-click | 分割线点击     |                |