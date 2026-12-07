## Spin 属性

| 属性   | 说明  | 类型 | 可选值  | 默认值 |
| ------ | ----- | ---- | --------| ------- |
| delay | 延迟显示加载效果的时间（防止闪烁） | number (毫秒) | - | — |
| indicator | 加载指示符，也可以通过具名插槽（见下表）传入 | vNode | - | — |
| size | 尺寸 | string | large / default /small | — |
| spinning | 是否为加载中状态 | boolean | - | true |
| tip | 当作为包裹元素时，可以自定义描述文案，也可以通过具名插槽（见下表）传入 | string | - | - |
| wrapper-class-name | 包装器的类属性 | string | - | - |

## Spin 插槽

| 插槽名 | 说明             |
| ------ | ---------------- |
| -      | Spin作为容器时包裹的内容 |
| tip      | 当作为包裹元素时，可以自定义描述文案 |
| indicator  | 加载指示符 |