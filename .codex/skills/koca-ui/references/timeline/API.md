
## Timeline 插槽

| 插槽名 | 说明 | 子标签
|----- |-------- |---------- |
| — | 时间戳 | Timeline-item

## Timeline-item 属性

| 参数      | 说明    | 类型      | 可选值       | 默认值   |
|---------- |-------- |---------- |-------------  |-------- |
| timestamp     | 时间戳 | string  | - | — |
| hide-timestamp  | 是否隐藏时间戳 | boolean | — | false |
| center  | 是否垂直居中 | boolean | — | false |
| placement | 时间戳位置 | string | top / bottom | bottom |
| type | 节点类型 | string | primary / success / warning / danger / info | - |
| color | 节点颜色 | string | hsl / hsv / hex / rgb | - |
| size | 节点尺寸 | string | normal / large | normal |
| icon | 自定义图标 | string / Component | — | - |
| hollow | 是否空心点 | boolean | — | false |

## Timeline-Item 插槽

| 插槽名 | 说明 |
|------|--------|
| — | Timeline-Item 的内容 |
| dot | 自定义节点 |
