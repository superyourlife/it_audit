
## 属性参数

| 参数            | 说明                      | 类型              | 可选值        | 默认值   |
|:--------------|:------------------------|-----------------|:-----------|-------|
| model-value / v-model | 绑定值                     | string          | -          | -     |
| height        | 组件高度                    | string / number | -          | -     |
| width         | 组件宽度                    | string / number | -          | -     |
| type          | 组件类型                    | string          | json/yaml  | json  |
| autosize      | 大小是否随内容自动变化,false时大小不变化 | boolean         | -          | false |
| loading       | 是否加载中                   | boolean         | -          | false |
| mode          | 组件模式,可编辑和只读             | string          | read/write | write |
| disabled      | 组件是否禁用                  | boolean         | -          | false |
| copy-btn-visible | 是否显示复制按钮                  | boolean         | -          | true |
| prop | form表单中时，绑定的model中的值 | string         | - | - |

## 方法

| 名称      | 说明     | 参数    |
|:--------|:-------|:------|
| setData | 修改组件的值 | 修改的内容 |
| getData | 获取组件的值 | -     |