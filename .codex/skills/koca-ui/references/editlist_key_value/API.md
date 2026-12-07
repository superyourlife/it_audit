
## 属性参数

| 参数 | 说明 | 类型 | 可选值 | 默认值 |
|:---|:---|---|:---|---|
| value / v-model | 绑定值 | array | - | - |
| size | 显示尺寸 | string | large/default/small | default |
| width | 输入框宽度 | number | - | auto |
| disabled | 是否禁用 | boolean | true/false | false |
| items | 表格的列项 | array | - | - |
| deleteable | 是否可以删除行 | Boolean | - | true |
| addable | 是否可以新增行 | Boolean | - | true |
| btns-algin | 最下面按钮方位 | String | - | right |
| item-width | 列项的宽度 | String，number | - | 200px |
| isAdd | 新增时，是否可以新增，返回对象时为新增数据 | function():boolean\|obj | - | - |
| isDelete | 判断当前行数据是否可以删除 | function(obj):boolean | - | - |
| isDisabled | 判断当前行数据是否禁用（即不可编辑） | function(obj):boolean | - | - |

## items列项配置

| 参数 | 说明 | 类型 | 可选值 | 默认值 |
|:---|:---|---|:---|---|
| prop | 列项key值 | string | - | - |
| label | 列名称 | string | - | - |
| width | 列项的宽度 | string | - | - |
| mold | 编辑框类型 | string | -- | input |
| formatter | 列项禁用时，自定义展示文本 | function | - | - |
| props | 编辑框的属性参数对象 | object | - | - |
| events | 编辑框的事件 | object | - | - |
