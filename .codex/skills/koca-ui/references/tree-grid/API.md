## config属性参数

| 参数 | 说明 | 类型 | 可选值 | 默认值 |
|:---|:---|---|:---|---|
| items | 组件表格的列项 | array | - | - |
| data | 展示数据 | array | - | - |
| btns | 操作栏显示按钮组 | array | - | - |
| config | 组件配置（具体配置见config属性参数表） | object | - | - |

## config属性参数

| 参数 | 说明 | 类型 | 可选值 | 默认值 |
|:---|:---|---|:---|---|
| height | 组件高度 | string, number | - | - |
| width | 组件宽度 | string, number | - | - |
| treeColumnIndex | 设置组件树结构展示的位置 | number | - | 0 |
| loading | 是否加载中 | boolean | - | false |
| icon | 每个树节点的图标 | string | - | - |
| icon-key | 每个树节点展示icon的key值。 | string | - | icon |
| multiple | 是否多选，出现多选框 | boolean | - | false |
| cascade | 是否级联选中 | boolean | - | true |
| showCheckbox | 是否显示复选框 | boolean | - | true |
| checkKey | 指定是否复选框key | string | - | isChecked |
| value-key | 通过指定key值，或方法，决定当前节点的唯一value值 | string | - | value |
| label-key | 通过指定key值，或key值数组，或方法，决定当前节点展示的文本。 | string, function | - | label |
| label-separater | 'label-key'为数组时的拼接符 | string, number | - | - |
| column_width | 表格中显示label的宽度 | number | - | - |
| children-key | 每个树节点标识子节点数组的key值。 | string | - | children |
| disabled-key | 通过指定key值，或方法，决定当前节点是否禁用 | string, function | - | disabled |
| visible-key | 通过指定key值，或方法，决定当前节点是否显示 | string, function | - | - |
| indentation | 子节点与父节点偏移量| number | - | 20 |
| expand | 设置树节点展开规则。true-全部展开，false-全部关闭；数组-打开指定value值的节点；数字-打开第几层的节点； | boolean,number,array | - | true |
| filter-node-method | 对树节点进行筛选时执行的方法，返回 true 表示这个节点可以显示，返回 false 则表示这个节点会被隐藏 | function(node, data) | - | - |
| btn-filter | 节点按钮过滤方法。 | function | - | - |
| border | 表格边框样式 | string,boolean | - | 1px solid #e6e6fa |
| headerBorder | 表格边框样式 | string,boolean | - | 1px solid #e6e6fa |
| stripe | 是否显示斑马纹 | boolean | - | false |
| headerAlign | 表头内容对齐方式 | string | - | center |
| headerHeight | 表头高度 | string | - | 45 |
| headerBackgroundColor | 表头背景颜色 | string | - | #87ceeb |
| headerColor | 表头字体颜色 | string | - | #555 |
| headerFontSize | 表头字体大小 | string | - | 16px |
| headerFontWeight | 表头字体粗细 | string | - | 800 |
| fontColor | 表格字体颜色 | string | - | #606266 |
| hoverRowBackground | 时候显示鼠标指针浮动行的样式 | boolean | - | true |
| btnMargin | 设置操作栏按钮的外边距 | string | - | 10px |
| btnAlign | 设置操作栏按钮的对齐方式 | string | - | null |
| btnColWidth | 设置操作栏按钮的宽度 | string | - | null |
| fontSize | 设置组件字体大小 | string | - | 14px |
| rowHeight | 设置组件行高 | string | - | 34 |
| dataAlign | 设置单元格内容的对齐方式 | string | - | center |
| dataFieldKey | 设置items中绑定value的key值 | string | - | prop |
| headerTextKey | 设置items中绑定label的key值 | string | - | text |
| showIndentLine | 设置是否显示节点连接线 | boolean | - | true |
| indentLineStyle | 设置节点连接线的样式 | string | dotted,dashed,solid | dotted |
| indentLineColor | 设置节点连接线的颜色 | string | - | #aaaaaa |
| isBtnFixed | 是否固定操作栏 | boolean | - | true |
| <span class="attr-add">showHeader</span> <kui-tag>V2.5.0</kui-tag> | 是否显示表头 | boolean | - | true |
| <span class="attr-add">useVirtual</span>（v2.6.0） | 是否支持大数据 | boolean | - | false |
| <span class="attr-add">excessRows</span>（v2.6.0） | useVirtual设置成true的情况下，上下缓冲区域的行数 | number | - | 5 |
| <span class="attr-add">visibleCount</span>（v2.6.0）| useVirtual设置成true的情况下，表格显示的行数 | number | - | 10 |

## data属性参数

| 参数 | 说明 | 类型 | 可选值 | 默认值 |
|:---|:---|---|:---|---|
| render | 自定义行渲染方法 | function(node,col,index)| - | - |
| renderProp | 配合render属性，自定义指定单元格渲染方法 | function(node,col,index)| - | - |

## items属性参数

| 参数 | 说明 | 类型 | 可选值 | 默认值 |
|:---|:---|---|:---|---|
| render | 自定义列渲染方法 | function(node,col,index)| - | - |
| headerRender | 自定义表头渲染方法 | function(node,col,index)| - | - |
| isScroll | 内容超出是否支持滚动 | boolean | - | false |

## 方法

| 方法名 | 说明 | 参数 |
|:---|:---|:---|
| update | 设置数据后，更新表格树组件视图 | - |
| expandAll | 展开全部折叠的节点 | - |
| foldAll | 折叠全部展开的节点 | - |
| expand | 根据行的Id，展开指定的节点 | id |
| fold | 根据行的Id，折叠指定的节点 | id |
| checkAll | 复选框全选 | - |
| uncheckAll | 清空复选框 | - |
| deCheck | 复选框反选 | - |
| checkByValue | 根据节点的value值，设置复选框选中的状态。 | value，check(设置状态), ischeckAllChild(是否选择所有子节点，默认true) |
| selectItemByValue | 根据节点的value值，设置行选中的状态。 | value |
| deselectItemByValue | 根据节点的value值，取消设置行选中的状态。 | value |
| deselectAll | 取消行选中状态 | - |
| getData | 获取所有节点数据 | - |
| getCurrentNode | 获取当前选择行的node | - |
| getCurrentId | 获取当前选择行的Id | - |
| getCurrentIndex | 获取当前选择行的index | - |

## 事件

| 名称 | 说明 | 回调参数 |
|:---|:---|:---|
| itemClick | 选择行时的回调 | id, index, node |
| onbeforeselect | 选择行前的回调 | event,dom,node |
| onafterselect | 行被点击后的回调 | event,dom,node |
| onbeforecheck | 复选框被点击前的回调 | event,dom,node |
| onaftercheck | 复选框被点击后的回调 | event,dom,node |
| onbeforeexpand | 节点展开/折叠前的回调 | event,dom,node |
| onafterexpand | 节点展开/折叠后的回调 | event,dom,node |
