## Table 属性

| 参数   | 说明 | 类型| 可选值| 默认值  |示例|
| --- | --- | ---- | --- | --- | --- |
| data| 显示的数据       | array      | — | — |✅    |
| height| Table 的高度，默认为自动高度。如果 height 为 number 类型，单位 px；如果 height 为 string 类型，则这个高度会设置为 Table 的 style.height 的值，Table 的高度会受控于外部样式。| string/number| — | — |❌   |
| max-height  | Table 的最大高度。合法的值为数字或者单位为 px 的高度。      | string/number| — | — |✅    |
| stripe| 是否为斑马纹 table | boolean    | — | false            |✅    |
| border| 是否带有纵向边框 | boolean    | — | true            | ✅ |
| size| Table 的尺寸     | ^[enum]`'large' \| 'default' \| 'small'`     |        | — |✅ |
| fit | 列的宽度是否自撑开 | boolean    | — | true|✅ |
| show-header | 是否显示表头     | boolean    | — | true|
| highlight-current-row           | 是否要高亮当前行 | boolean    | — | false            |
| current-row-key| 当前行的 key，只写属性 | String,Number  | — | —   |
| row-class-name | 行的 className 的回调方法，也可以使用字符串为所有行设置一个固定的 className。| Function({row, rowIndex})/String| — | —   |
| row-style   | 行的 style 的回调方法，也可以使用一个固定的 Object 为所有行设置一样的 Style。| Function({row, rowIndex})/Object| — | —   |
| cell-class-name| 单元格的 className 的回调方法，也可以使用字符串为所有单元格设置一个固定的 className。         | Function({row, column, rowIndex, columnIndex})/String| — | —   |
| cell-style  | 单元格的 style 的回调方法，也可以使用一个固定的 Object 为所有单元格设置一样的 Style。         | Function({row, column, rowIndex, columnIndex})/Object| — | —   |
| header-row-class-name           | 表头行的 className 的回调方法，也可以使用字符串为所有表头行设置一个固定的 className。         | Function({row, rowIndex})/String| — | —   |
| header-row-style  | 表头行的 style 的回调方法，也可以使用一个固定的 Object 为所有表头行设置一样的 Style。         | Function({row, rowIndex})/Object| — | —   |
| header-cell-class-name          | 表头单元格的 className 的回调方法，也可以使用字符串为所有表头单元格设置一个固定的 className。 | Function({row, column, rowIndex, columnIndex})/String| — | —   |
| header-cell-style | 表头单元格的 style 的回调方法，也可以使用一个固定的 Object 为所有表头单元格设置一样的 Style。 | Function({row, column, rowIndex, columnIndex})/Object| — | —   |
| header-text-wrap<VersionTag>5.0.1</VersionTag> | 表头单元格内文本是否换行展示 | boolean | — | false |
| row-key     | 行数据的 Key，用来优化 Table 的渲染；在使用 reserve-selection 功能与显示树形数据时，该属性是必填的。类型为 String 时，支持多层访问：`user.info.id`，但不支持 `user.info[0].id`，此种情况请使用 `Function`。 | Function(row)/String            | — | —   |
| empty-text  | 空数据时显示的文本内容，也可以通过 `#empty` 设置     | String| — | 暂无数据           |
| default-expand-all| 是否默认展开所有行，当 Table 包含展开行存在或者为树形表格时有效     | Boolean     | — | false |
| expand-row-keys| 可以通过该属性设置 Table 目前的展开行，需要设置 row-key 属性才能使用，该属性为展开行的 keys 数组。           | Array | — |     |
| default-sort| 默认的排序列的 prop 和顺序。它的`prop`属性指定默认的排序的列，`order`指定默认排序的顺序 | ^[Object]`{prop: 'name', order: 'ascending'}`| -- | 如果只指定了`prop`, 没有指定`order`, 则默认顺序是 ascending |
| tooltip-effect | tooltip `effect` 属性      | ^[enum]`'dark' \| 'light'` | -      |     |
| show-summary| 是否在表尾显示合计行       | Boolean     | — | false |
| sum-text    | 合计行第一列的文本         | String| — | 合计|
| summary-method | 自定义的合计计算方法       | Function({ columns, data })     | — | —   |
| span-method | 合并行或列的计算方法       | Function({ row, column, rowIndex, columnIndex })     | — | —   |
| select-on-indeterminate         | 在多选表格中，当仅有部分行被选中时，点击表头的多选框时的行为。若为 true，则选中所有行；若为 false，则取消选择所有行       | Boolean     | — | true|
| indent| 展示树形数据时，树节点的缩进     | Number| — | 16  |
| lazy  | 是否懒加载子节点数据       | Boolean     | — | —   |
| load  | 加载子节点数据的函数，lazy 为 true 时生效，函数第二个参数包含了节点的层级信息| Function(row, treeNode, resolve)| — | —   |
| tree-props  | 渲染嵌套数据的配置选项     | ^[Object]`{ hasChildren: 'hasChildren', children: 'children' }` | — |       |
| header-align| 表头对齐方式  |  ^[enum]`'left' \| 'center' \| 'right'` |  | —   |
| cols-hide   | 是否可以右键表头隐藏列     | boolean     | - | false |
| row-draggable  | 是否可以行拖拽| boolean     | - | false |
| after-row-drag | 拖拽后回调事件，配合拖拽功能使用 | Function(event, data)           | - | -   |
| table-layout| 设置表格单元、行和列的布局方式   | ^[enum]`'fixed' \| 'auto'` |     | fixed 若要使该属性生效，须设置tableColumn `showOverflowToolti` 属性为`false` |
| scrollbar-always-on| 总是显示滚动条| boolean     | - | false |
| items | 表格的列项,配置参考表格项【kui-table-\*\*\*】属性参数| array | - | -   |
| export-url  | 导出接口 url  | string| - | -   |
| export-type | 导出接口类型  | ^[enum]`'post' \| 'get' \| 'put' \| 'delete' \| 'patch'` |       | post|
| export-table| 表格是否允许导出           | boolean     | - | false |
| export-file-type  | 导出文件格式  | ^[enum]`'pbf' \| 'txt' \| 'xlsx'` |     | -   |
| export-file-name  | 导出文件名字  | string| - | -   |
| export-remote  | 是否由后台导出,为 false 时后台导出, 为 true 时为前端自定义导出 ，前端自定义导出需配置 rowKey 并且设置 kui-table-select    | boolean     | - | false |
| bex-request-params| 后台导出参数  | ^[Object]`{serviceName: '',apiUrl: '',startIndex: 1,endIndex: 100000,param: {} } serviceName：服务名,apiUrl：径,param: 请求参数,startIndex：开始记录位置(包含),endIndex：结束记录位置(包含)` | - | -   |
| show-prop-arr  | 允许表格中只展示部分选项   | Array | - | -   |
| empty-cell-text| 单元格内容为空时默认显示   | string| - | -   |
| tooltip-options<VersionTag>4.4.0</VersionTag> | 溢出 tooltip 的选项，参考 tooltip 组件的属性         | object| [参考 tooltip 组件](/components/comp_web/other/tooltip) | `{copy: true}`     |
| show-return-top<VersionTag>4.7.0</VersionTag> | 显示返回顶部按钮 | boolean | - | false |
| auto-hide-return-top<VersionTag>4.7.0</VersionTag> | 是否自动隐藏返回顶部按钮，开启`showReturnTop`生效 | boolean | - | true |
| show-default-append-loading<VersionTag>4.7.0</VersionTag> | 显示默认附加行加载 | boolean | - | false |
| append-loading-in-last-row<VersionTag>4.7.0</VersionTag> | 附加行加载是否显示在最后一行 | boolean | - | false |
| content-adaptable <VersionTag>5.1.0</VersionTag> | 表格列宽根据内容自适应，完整展示单元格中的内容 | boolean | - | false |



## Table 事件

| 事件名| 说明 | 参数 |
| --- | --- | --- |
| select| 当用户手动勾选数据行的 Checkbox 时触发的事件  | row, selected, selection|
| select-all         | 当用户手动勾选全选 Checkbox 时触发的事件      | selection|
| selection-change   | 当选择项发生变化时会触发该事件 | selection|
| cell-mouse-enter   | 当单元格 hover 进入时会触发该事件| row, column, cell, event|
| cell-mouse-leave   | 当单元格 hover 退出时会触发该事件| row, column, cell, event|
| cell-click         | 当某个单元格被点击时会触发该事件 | row, column, cell, event|
| cell-dblclick      | 当某个单元格被双击击时会触发该事件            | row, column, cell, event|
| row-click          | 当某一行被点击时会触发该事件   | row, column, event    |
| row-contextmenu    | 当某一行被鼠标右键点击时会触发该事件          | row, column, event    |
| row-dblclick       | 当某一行被双击时会触发该事件   | row, column, event    |
| header-click       | 当某一列的表头被点击时会触发该事件            | column, event         |
| header-contextmenu | 当某一列的表头被鼠标右键点击时触发该事件      | column, event         |
| sort-change        | 当表格的排序条件发生变化的时候会触发该事件    | `{ column, prop, order }`            |
| filter-change      | 当表格的筛选条件发生变化的时候会触发该事件，参数的值是一个对象，对象的 key 是 column 的 columnKey，对应的 value 为用户选择的筛选条件的数组。 | filters |
| current-change     | 当表格的当前行发生变化的时候会触发该事件，如果要高亮当前行，请打开表格的 highlight-current-row 属性 | currentRow, oldCurrentRow            |
| header-dragend     | 当拖动表头改变了列的宽度的时候会触发该事件    | newWidth, oldWidth, column, event    |
| expand-change      | 当用户对某一行展开或者关闭的时候会触发该事件（展开行时，回调的第二个参数为 expandedRows；树形表格时第二参数为 expanded）      | row, (expandedRows \| expanded)      |
| selected-header    | 当用户导出时选择表格列项的时候会触发该事件    | headerCheckedList     |
| export-selected    | 当用户导出时选中的值发生变化时会触发该事件    | exportSelectedCol，headerCheckedList |
| export-before      | 当用户导出请求前会触发该事件，参数是导出请求的参数         | params  |
| append-loading-start<VersionTag>4.7.0</VersionTag> | 附加行加载开始 | - |
| append-loading-end<VersionTag>4.7.0</VersionTag> | 附加行加载结束 | - |

## Table 方法

| 方法名| 说明      | 参数         |
| --- | --- | --- |
| clearSelection     | 用于多选表格，清空用户的选择          | —            |
| toggleRowSelection | 用于多选表格，切换某一行的选中状态，如果使用了第二个参数，则是设置这一行选中与否（selected 为 true 则选中）| row, selected|
| toggleAllSelection | 用于多选表格，切换全选和全不选        | -            |
| toggleRowExpansion | 用于可展开表格与树形表格，切换某一行的展开状态，如果使用了第二个参数，则是设置这一行展开与否（expanded 为 true 则展开） | row, expanded|
| setCurrentRow      | 用于单选表格，设定某一行为选中行，如果调用时不加参数，则会取消目前高亮行的选中状态。 | row          |
| clearSort          | 用于清空排序条件，数据会恢复成未排序的状态  | —            |
| clearFilter        | 不传入参数时用于清空所有过滤条件，数据会恢复成未过滤的状态，也可传入由 columnKey 组成的数组以清除指定列的过滤条件       | columnKey    |
| doLayout           | 对 Table 进行重新布局。当 Table 或其祖先元素由隐藏切换为 显示时，可能需要调用此方法  | —            |
| sort| 手动对 Table 进行排序。参数`prop`属性指定排序列，`order`指定排序顺序。         | prop: string, order: string |
| scrollTo           | 滚动到一组特定坐标       | `(options: ScrollToOptions  | number, yCoord?: number)` |
| setScrollTop       | 设置垂直滚动位置         | top          |
| setScrollLeft      | 设置水平滚动位置         | left         |
| export| 触发表格导出事件,下载导出文件         | -            |

## Table 插槽

| name   | 说明| 子标签       |
| ----------- | --- | ------------ |
| -      | 自定义默认内容          | kui-table-\* |
| append | 插入至表格最后一行之后的内容，如果需要对表格的内容进行无限滚动操作，可能需要用到这个 slot。若表格有合计行，该 slot 会位于合计行之上。 | -            |
| expand | 展开行展开的内容        | -            |
| 对应列内容的字段名，也就是 table-column 的 prop | 自定义指定列的内容      | -            |
| 对应列内容的字段名+Header        | 自定义指定列的表头      | -            |
| empty  | 当数据为空时自定义的内容| -            |

## Table-column 属性

| 参数   | 说明 | 类型 | 可选值| 默认值|
| --- | --- | --- | --- | --- |
| type   | 对应列的类型。如果设置了 `selection` 则显示多选框；如果设置了 `radio` 则显示单选框；如果设置了 `index` 则显示该行的索引（从 1 开始计算）；如果设置了 `expand` 则显示为一个可展开的按钮 | string  | selection/radio/index/expand   | — |
| index  | 如果设置了 `type=index`，可以通过传递 `index` 属性来自定义索引          | number, Function(index)  | -     | - |
| column-key            | column 的 key，如果需要使用 filter-change 事件，则需要此属性标识是哪个 column 的筛选条件            | string  | —     | — |
| label  | 显示的标题 | string  | —     | — |
| prop   | 对应列内容的字段名，也可以使用 property 属性  | string  | —     | — |
| width  | 对应列的宽度  | string  | —     | — |
| min-width| 对应列的最小宽度，与 width 的区别是 width 是固定的，min-width 会把剩余宽度按比例分配给设置了 min-width 的列  | string  | —     | — |
| fixed  | 列是否固定在左侧或者右侧，true 表示固定在左侧 | string, boolean          | true, left, right  | — |
| render-header         | 列标题 Label 区域渲染使用的 Function          | Function({ column, $index })`           | —     | — |
| sortable | 对应列是否可以排序，如果设置为 'custom'，则代表用户希望远程排序，需要监听 Table 的 sort-change 事件 | boolean, string          | true, false, 'custom'    | false|
| sort-method           | 对数据进行排序的时候使用的方法，仅当 sortable 设置为 true 的时候有效，需返回一个数字，和 Array.sort 表现一致 | Function(a, b)           | —     | — |
| sort-by| 指定数据按照哪个属性进行排序，仅当 sortable 设置为 true 且没有设置 sort-method 的时候有效。如果 sort-by 为数组，则先按照第 1 个属性排序，如果第 1 个相等，再按照第 2 个排序，以此类推 | String/Array/Function(row, index)       | —     | — |
| sort-orders           | 数据在排序时所使用排序策略的轮转顺序，仅当 sortable 为 true 时有效。需传入一个数组，随着用户点击表头，该列依次按照数组中元素的顺序进行排序   | array| 数组中的元素需为以下三者之一：`ascending` 表示升序，`descending` 表示降序，`null` 表示还原为原始顺序 | ['ascending', 'descending', null] |
| resizable| 对应列是否可以通过拖动改变宽度（需要在 kui-table 上设置 border 属性为真） | boolean | —     | true |
| formatter| 用来格式化内容| Function(row, column, cellValue, index) | —     | — |
| show-overflow-tooltip | 当内容过长被隐藏时显示 tooltip | Boolean | —     | false|
| align  | 对齐方式   | String  | left/center/right  | left |
| header-align          | 表头对齐方式，若不设置该项，则使用表格的对齐方式    | String  | left/center/right  | — |
| header-text-wrap<VersionTag>5.0.1</VersionTag> | 表头单元格内文本是否换行展示 | boolean | — | false |
| class-name            | 列的 className| string  | —     | — |
| label-class-name      | 当前列标题的自定义类名         | string  | —     | — |
| selectable            | 仅对 type=selection 的列有效，类型为 Function，Function 的返回值用来决定这一行的 CheckBox 是否可以勾选    | Function(row, index)     | —     | — |
| reserve-selection     | 仅对 type=selection 的列有效，类型为 Boolean，为 true 则会在数据更新之后保留之前选中的数据（需指定 `row-key`）  | Boolean | —     | false|
| filters| 数据过滤的选项，数组格式，数组中的元素需要有 text 和 value 属性。       | Array[{ text, value }]   | —     | — |
| filter-placement      | 过滤弹出框的定位 | String  | 与 Tooltip 的 `placement` 属性相同           | — |
| filter-multiple       | 数据过滤的选项是否多选         | Boolean | —     | true |
| filter-method         | 数据过滤使用的方法，如果是多选的筛选项，对每一条数据会执行多次，任意一次返回 true 就会显示。        | Function(value, row, column)            | —     | — |
| filtered-value        | 选中的数据过滤项，如果需要自定义表头过滤的渲染方式，可能会需要此属性。  | Array| —     | — |
| render-cell           | 自定义展示内容。方法实现：通过渲染函数`h()`方法构造展示内容| function(row, value, column)            | —     | — |
| style-cell            | 列项内容展示的样式，样式对象，或样式对象组成的数组  | function(row, value, column)            | —     | — |
| format | 内容格式化，支持日期格式化和千分位格式化      | string  | yyyyMMdd,yyyy 年 MM 月 dd 日,yyyy/MM/dd,yyyy-MM-dd,timestamp,thousands  | — |
| renderType | table-column默认配置，包括状态、进度条、tag                                                                                      | string,object,function | state,progress,tag等组件                                             | — |
| auto-width | 表格列宽根据内容自适应，完整展示单元格中的内容 | boolean | - | false |

## Table-column 插槽

| name       | 说明        |
| ------------------------- | ---- |
| —          | 自定义列的内容，参数为 `{ row, column, $index }`     |
| 对应列内容的字段名        | 自定义指定列的内容，参数为 `{ row, column, $index }` |
| header     | 自定义表头的内容. 参数为 `{ column, $index }`        |
| 对应列内容的字段名+Header | 自定义指定表头的内容. 参数为 `{ column, $index }`    |
