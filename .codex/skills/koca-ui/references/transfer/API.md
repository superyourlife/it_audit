## 属性参数

| 参数 | 说明 | 类型 | 可选值 | 默认值 | 示例 |
|:----|:----|----|:----|----|----|
| value / v-model | 绑定值 | array | - | - |✅    |
| panel-width | 单个组件面板宽度 | number,string | - | - |❌    |
| height | 组件高度 | number,string | - | - |❌    |
| data | 穿梭框的数据源 | array[{ value, label, disabled }] | - | [] |✅    |
| options(下个版本将弃用, 推荐使用data) | 穿梭框的数据源 | array[{ value, label, disabled }] | - | [] |❌    |
| opts(下个版本将弃用, 推荐使用data) | 穿梭框的数据源 | array[{ value, label, disabled }] | - | [] |❌    |
| value-key | 指定选项绑定的value的key | string | - | value | ✅|
| label-key | 指定选项绑定的label的key | string | - | label |✅|
| disabled-key | 指定单个选项禁用的key | string | - | disabled |✅   |
| label-separater | label分隔符 | string | - | '-' |✅    |
| dict | 使用数据字典 | string | - | - |❌    |
| load-filter | 数据源加载过滤参数，支持字符、方法和数组格式 | string,array,function | - | - |✅    |
| titles | 自定义列表标题 | array | - | ['List 1', 'List 2'] |✅|
| filterable | 是否可搜索 | boolean | true/false | false |✅|
| filter-placeholder | 搜索框文字提示 | string | - | Enter keyword |✅|
| filter-method | 自定义搜索方法 | function | - | - |✅    |
| target-order | 右侧列表元素的排序策略：若为 original，则保持与数据源相同的顺序；若为 push，则新加入的元素排在最后；若为 unshift，则新加入的元素排在最前 | string | original / push / unshift | original |✅    |
| button-texts | 自定义按钮文案 | array | - | [] |✅|
| render-content | 自定义数据项渲染函数 | function(h, option) | - | - |✅|
| left-default-checked | 初始状态下左侧列表的已勾选项的 key 数组 | array | - | [] |✅|
| right-default-checked | 初始状态下右侧列表的已勾选项的 key 数组 | array | - | [] |✅|
| tips<VersionTag>V2.6.0</VersionTag> | 提示信息 | string | - | - |✅    |
| draggable<VersionTag>V5.0.1</VersionTag> | 是否可拖拽 | boolean | true/false | false |✅  |
| after-drag<VersionTag>V5.0.1</VersionTag> | 拖拽后回调函数 | function(event, direction, value, data) | - | - |❌    |
| props | 数据源的字段别名 | object | - | - |✅|
| format | 列表顶部勾选状态文案 | object | - | {} |✅|


## Slot

| name | 说明 |
|:----|:----|
| left-footer | 左侧列表底部的内容 |
| right-footer | 右侧列表底部的内容 |

## Scoped Slot

| name | 说明 |
|:----|:----|
| - | 自定义数据项的内容，参数为 { option } |

## Methods

| 方法名 | 说明 | 参数 |
|:----|:----|:----|
| clearQuery | 清空某个面板的搜索关键词 | 'left' / 'right'，指定需要清空的面板 |

## 事件

| 名称 | 说明 | 回调参数 |
|:---|:---|:---|
| change | 右侧列表元素变化时触发 | 当前值、数据移动的方向（'left' / 'right'）、发生移动的数据 key 数组 |
| left-check-change | 左侧列表元素被用户选中 / 取消选中时触发 | 当前被选中的元素的 key 数组、选中状态发生变化的元素的 key 数组 |
| right-check-change | 右侧列表元素被用户选中 / 取消选中时触发 | 当前被选中的元素的 key 数组、选中状态发生变化的元素的 key 数组 |
| mounted<Badge>V2.7.0</Badge> | 组件初始化的时候触发 | 组件上下文 |
