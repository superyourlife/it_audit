
## 属性参数

| 参数       | 说明                                      | 类型           | 可选值 | 默认值 |
| :--------- | :---------------------------------------- | -------------- | :----- | ------ |
| height     | 组件高度                                  | string, number | -      | -      |
| width      | 组件宽度                                  | string, number | -      | -      |
| data       | 显示的数据,由每一列项的属性值组成对象数组 | array          | -      | -      |
| items      | 表格的列项,具体配置参考 items 属性参数    | array          | -      | -      |
| editable   | 是否可以编辑行                            | Boolean        | -      | true   |
| deletable  | 是否可以删除行                            | Boolean        | -      | true   |
| addable    | 是否可以新增行                            | Boolean        | -      | true   |
| draggable  | 是否可以拖拽行                            | Boolean        | -      | true   |
| btns-align | 最下面按钮方位                            | String         | -      | right  |

## 事件

| 方法名         | 说明                 | 参数       |
| :------------- | :------------------- | :--------- |
| rowSave        | 单独每一行确认的回调 | obj        |
| onAdd          | 添加表格触发函数     | -          |
| after-row-drag | 拖拽之后回调         | event,data |
| after-delete | 删除之后回调         | event,data |

## items 属性参数

| 参数      | 说明                                            | 类型                                        | 可选值 | 默认值 |
| :-------- | :---------------------------------------------- | ------------------------------------------- | :----- | ------ |
| prop      | 列项 key 值                                     | string                                      | -      | -      |
| width     | 组件宽度                                        | string, number                              | -      | auto   |
| label     | 列项的 lable 值                                 | string                                      | -      | -      |
| mold      | 编辑框类型                                      | string                                      | -      | input  |
| props     | 编辑框属性,具体属性配置参考编辑框类型的属性参数 | object                                      | -      | -      |
| events    | 编辑框事件                                      | object,具体事件配置参考编辑框类型的事件参数 | -      | -      |
| formatter | 格式化列函数                                    | function(data,value)                        | -      | -      |
| dict      | 数据字典的 key 值 | string| -      | -      |
| visible<VersionTag>v4.3.0</VersionTag>      | 当前列是否可见 | boolean| -      | true      |
