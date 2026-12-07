

## 属性参数

| 参数                     | 说明                                                             | 类型                    | 可选值               | 默认值                                                       |
|------------------------|----------------------------------------------------------------|-----------------------|-------------------|-----------------------------------------------------------|
| select-mode            | 全选模式,为1时，组件以v-model形式暴露勾选数据。为2时，组件暴露3个数据：用户是否已全选，排除数据，勾选数据     | string                | 1,2               | 1                                                         |
| data                   | 列表数据                                                           | array                 | -                 | -                                                         |
| v-model/modelValue     | 绑定值，暴露选中的值。注：selectedData,excludeData只能直接使用data内的数据，不能构造新对象传入。 | object                | -                 | `{isSelectedAll:null, selectedData: [], excludeData:[] }` |
| width                  | 宽度                                                             | number                | -                 | -                                                         |
| height                 | 列表的高度（不包括头部），设置为百分比时，父元素必须设置高度，否则可能会因为高度过大，导致浏览器崩溃             | number，string（百分比）    | -                 | -                                                         |
| max-height             | 最大高度                                                           | number                | -                 | -                                                         |
| row-height             | 行高， 开启虚拟滚动时，默认行高为30px                                          | number                | -                 | -                                                         |
| data-change-scroll-top | 开启虚拟滚动后，数据变化是否滚动到顶部                                            | Boolean               | true,false        | true                                                      |
| size                   | 组件尺寸                                                           | string                | large / default /small | -                                                         |
| value-key              | value字段,需保持唯一                                                  | string                | -                 | value                                                     |
| label-key              | 显示字段                                                           | string,array,function | -                 | label                                                     |
| filter-key             | 过滤字段                                                           | string,array          | -                 | 与label-key保持一致                                            |
| label-separator        | label拼接符号 ，当label-key为数组时有效                                    | string                | -                 | "-"                                                       |
| icon                   | 图标                                                             | string,function       | -                 | -                                                         |
| filterable             | 是否支持筛选                                                         | Boolean               | true,false        | false                                                     |
| filter-box-width       | 筛选框宽度                                                          | number                | -                 | -                                                         |
| placeholder            | 筛选框输入提示                                                        | string                | -                 | -                                                         |
| show-count             | 是否显示总条数                                                        | Boolean               | true,false        | false                                                     |
| selectable             | 是否支持选择                                                         | Boolean               | true,false        | false                                                     |
| btns                   | 列表项右侧按钮                                                        | array                 | -                 | -                                                         |
| btn-filter             | 列表项右侧按钮过滤方法                                                    | function              | -                 | -                                                         |
| btns-toolbar           | 工具栏按钮                                                          | array                 | -                 | -                                                         |
| max-btn-num            | 列表项右侧按钮，最大显示按钮个数                                               | number                | -                 | 1                                                         |
| max-toolbar-btn-num    | 工具栏按钮最大显示个数                                                    | number                | -                 | 根据宽度自动计算                                                  |
| btns-toolbar-float     | 工具栏按钮位置                                                        | string                | left, right       | right                                                     |
| show-selected          | 是否显示已选择列表                                                      | boolean               | true,false        | true                                                      |
| selected-dlg-width     | 已选择列表弹窗宽度                                                      | number                | -                 | 300                                                       |
| selected-dlg-height    | 已选择列表弹窗高度,开启虚拟滚动时，默认高度为500px                                   | number                | -                 | -                                                         |
| selected-item-width    | 已选择列表项宽度                                                       | number                | -                 | -                                                         |
| selected-item-col-span | 已选择列表项列数                                                       | number                | -                 | 3                                                         |
| selected-row-height    | 已选中项行高                                                         | number                | -                 | -                                                         |
| tooltip-effect         | 文本超长，提示框主题色                                                    | string                | light, dark       | light                                                     |
| current-node-key       | 当前选中的节点                                                        | string, number        | -                 | -                                                         |
| show-with-html         | 是否以innerHtml形式展示列表项                                               | boolean               | true,false        | true                                                      |
| stripe                 | 是否为斑马纹列表                                                                                                  | boolean                  | -                      | false                                                     |
| row-gap                | 列表行间距                                                                                                        | number                   | -                      | 4                                                         |
| show-header | 是否显示顶部 | boolean | - | true |
| check-on-click-node<VersionTag>5.0.1</VersionTag> | 配合 `selecable` 使用，点击节点时是否选中 | boolean | - | true |
| highlight-current | 是否高亮当前节点 | boolean | - | true |
| highlight-checked-label | 选中项是否高亮 | boolean | - | false |

## 事件

| 事件名           | 说明                       | 参数             |
|---------------|--------------------------|----------------|
| select        | 用户手动勾选数据行的checkbox时触发的事件 | selection， row |
| select-all    | 用户手动勾选全选checkbox时触发的事件   | selection      |
| select-change | 当选择项发生变化时触发该事件           | selection      |
| node-click    | 列表项被点击时触发的事件             | row            |
| filter-change | 输入框内容改变触发的事件              | `(filterKeyword: string, filteredData: any[], e: KeyboardEvent) => void` |
| filter-confirm | 筛选按钮点击触发的事件              | `(filterKeyword: string, filteredData: any[]) => void` |

## 方法

| 方法名             | 说明                                         | 参数  |
|-----------------|--------------------------------------------|-----|
| getSelected     | 开始选择时，获取已选中的列表项                            | -   |
| clearSelection  | 清空所有选择                                     | -   |
| setCurrentKey   | 通过 key 设置某个节点的当前选中状态，默认使用列表数据的`value`作为key | -   |
| doLayout   | 手动触发列表高度更新 | -   |

## 插槽

| 插槽名          | 说明                | 参数      |
|--------------|-------------------|---------|
| -            | 默认插槽，兼容旧版kui-list | obj,idx |
| label        | 列表项插槽，自定义列表项      | row,idx |
| label-right  | 列表项插槽，自定义列表项右侧按钮  | row，idx |
| toolbar-btns | 工具栏按钮插槽，自定义按钮     |
