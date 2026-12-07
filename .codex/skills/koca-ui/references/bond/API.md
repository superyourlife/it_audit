### 参数属性

| 属性名                                          | 说明                                                                         | 类型                   | 可选值            | 默认值                | 示例 |
| ----------------------------------------------- | ---------------------------------------------------------------------------- | ---------------------- | ----------------- | --------------------- | ---- |
| v-model/value                                   | 组件的值                                                                     | string/number          | -                 | -                     | ✅   |
| disabled                                        | 是否禁用                                                                     | boolean                | —                 | false                 | ✅   |
| prop                                            | form 表单中时，绑定的 model 中的值                                           | string                 | -                 | -                     | ✅   |
| size                                            | 显示尺寸                                                                     | string                 | medium/small/mini | mini                  | ✅   |
| width                                           | 输入框宽度                                                                   | number                 | -                 | -                     | ✅   |
| label-width                                     | 标签栏宽度,百分比宽度                                                        | number,string          | -                 | 50%                   | ✅   |
| value-key                                       | 指定 value 的 key                                                            | string                 | -                 | value                 | ✅   |
| label-key                                       | 指定 label 的 key                                                            | string/array/function  | -                 | label                 | ✅   |
| value-title                                     | 指定 value 的标题                                                            | string                 | -                 | 证券代码              | ✅   |
| label-title                                     | 指定 label 的标题                                                            | string                 | -                 | 证券名称              | ✅   |
| table-value-width                               | 表格中 value 列宽                                                            | number,string          | -                 | -                     | ✅   |
| table-label-width                               | 表格中 label 列宽                                                            | number,string          | -                 | -                     | ✅   |
| show-prop-arr                                   | 允许表格中只展示部分选项                                                     | array                  | -                 | []                    | ✅   |
| prop-order                                      | 可指定除 label、value 以外的显示列顺序及列配置，可参考 kui-table-column 配置 | array                  | -                 | -                     | ✅   |
| content-adaptable                               | 表格内容是否自适应                                                           | boolean                | -                 | false                 | ❌   |
| tag-format-callback                             | 自定义选择框标签文本格式                                                     | function               | -                 | -                     | ❌   |
| label-title                                     | 指定 label 的标题                                                            | string                 | -                 | 证券名称              | ❌   |
| query-url                                       | 查询地址                                                                     | string                 | -                 | -                     | ❌   |
| query-param                                     | 查询参数                                                                     | object                 | -                 | -                     | ❌   |
| query-key                                       | 查询接口参数名                                                               | string/array           | -                 | [value-key,label-key] | ✅   |
| query-type                                      | 查询接口类型                                                                 | string                 | post/get          | post                  | ❌   |
| max-count                                       | 最大返回条数                                                                 | number                 | -                 | 10                    | ✅   |
| max-count-key                                   | 最大返回条数接口参数名                                                       | string                 | -                 | maxCount              | ❌   |
| debounce                                        | 查询数据防抖延时                                                             | number                 | -                 | 300                   | ❌   |
| clearable                                       | 是否可请空选项                                                               | boolean                | -                 | false                 | ✅   |
| label-separater                                 | 选项展示信息分隔符                                                           | string                 | -                 | '-'                   | ❌   |
| loading                                         | 是否加载状态                                                                 | Boolean                | -                 | false                 | ❌   |
| no-data-text                                    | 无数据显示文本                                                               | string                 | -                 | 暂无数据              | ❌   |
| popper-class                                    | 下拉框的类名                                                                 | string                 | -                 | -                     | ❌   |
| char-num                                        | 从输入第 n 个字符开始匹配                                                    | number                 | -                 | 1                     | ❌   |
| highlight                                       | 是否高亮显示匹配字符                                                         | Boolean                | true,false        | true                  | ✅   |
| highlight-color                                 | 高亮颜色                                                                     | string                 | -                 | #ff0000               | ✅   |
| multiple                                        | 是否多选                                                                     | boolean                | -                 | false                 | ✅   |
| unique-key                                      | 自定义选项唯一的 key                                                         | string/number/function | -                 | -                     | ✅   |
| manual-input                                    | 是否支持用户手动输入值                                                       | Boolean                | -                 | true                  | ❌   |
| trans-query-data<VersionTag>V5.1.0</VersionTag> | 入参为 data, 对 data 进行转换                                                | Function               | -                 | undefined             | ❌   |

### 事件

| 名称          | 说明                                         | 参数          | 示例 |
| ------------- | -------------------------------------------- | ------------- | ---- |
| input         | 输入值发生改变时触发                         | （value）     | ❌   |
| blur          | 在 Input 失去焦点时触发                      | （event）     | ❌   |
| focus         | 在 input 获得焦点时触发                      | (event)       | ❌   |
| clear         | 在点击由 clearable 属性生成的清空按钮时触发  | -             | ✅   |
| remove-tag    | 多选模式下移除 tag 时触发                    | 移除的 tag 值 | ❌   |
| select-change | 选中事件                                     | (value)       | ✅   |
| querySuccess  | 修改值后如果调用远程查询，远程查询成功的回调 |               | ❌   |

### 插槽

| 插槽名  | 说明           | 参数    | 示例 |
| ------- | -------------- | ------- | ---- |
| default | 下拉框默认插槽 | options | ❌   |
