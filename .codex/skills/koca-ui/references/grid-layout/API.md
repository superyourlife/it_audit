## Grid Layout 属性

| 参数      | 说明          | 类型      | 可选值                           | 默认值  |
|---------- |-------------- |---------- |--------------------------------  |-------- |
| layout | 网格初始布局数据，其类型为一个数组，数组中每一项必须具有i,x,y,w和h属性，具体可参考下面的Grid Item属性 | array[object] | - | - |
| responsive-layouts | 每种页面宽度对应的初始布局数据，object的键是每个宽度的名称【可参考`breakpoints`属性】，值为对应的layout数据 | object | - | - |
| col-num | 网格列数 | number | - | 12|
| row-height | 单行的高度 | number | - | 150 |
| max-rows | 网格中的最大行数 | number | - | Infinity |
| margin | 网格内元素的边距 | array | - | [10, 10] |
| is-draggable | 元素是否可拖拽 | boolean | - | true |
| is-resizable | 元素是否可缩放 | boolean | - | true |
| is-mirrored | 元素是否水平反转 | boolean | - | false |
| is-bounded | 元素拖动时是否可超出网格边界 | boolean | - | false |
| vertical-compact | 布局是否垂直方向上紧凑 | boolean | - | true |
| auto-size | 网格高度是否被内容撑开 | boolean | - | true |
| prevent-collision | 元素被拖动时其他元素是否被固定 | boolean | - | false |
| use-css-transforms | 元素的位置是否使用CSS transform属性 | boolean | - | true |
| responsive | 布局是否应响应窗口宽度变化 | boolean | - | false |
| breakpoints | 为响应式布局定义的各断点数据，表示不同的宽度：`lg（大）`｜`md（中）`｜`sm（小）`｜`xs（很小）`｜`xxs（特小）` | Object | - | { lg: 1200, md: 996, sm: 768, xs: 480, xxs: 0 } |
| cols | 定义各断点的列数 | Object | - | { lg: 12, md: 10, sm: 6, xs: 4, xxs: 2 } |
| transformScale | 网格元素的缩放比例 | number | - | 1 |


## Grid Item 属性

| 参数      | 说明          | 类型      | 可选值                           | 默认值  |
|---------- |-------------- |---------- |--------------------------------  |-------- |
| i | 唯一标识符 | string | - | - |
| x | 初始水平位置（应放置在哪一列） | number | - | - |
| y | 初始垂直位置（应放置在哪一行） | number | - | - |
| w | 初始宽度 | number | - | - |
| h | 初始高度 | number | - | - |
| minW | 最小宽度 | number | - | 1 |
| minH | 最小高度 | number | - | 1 |
| maxW | 最大宽度 | number | - | Infinity|
| maxH | 最大高度 | number | - | Infinity |
| is-draggable | 是否可拖拽（如果值为null，则它将从grid layout继承） | boolean | - | null |
| is-resizable | 是否可缩放（如果值为null，则它将从grid layout继承）| boolean | - | null |
| is-bounded | 拖动时是否可超出网格边界（如果值为null，则它将从grid layout继承） | boolean | - | null |
| static | 是否为静态（不会被拖动、调整大小，不会受其他元素影响） | boolean | - | false |
| drag-ignore-from | 哪些元素不应该触发元素的拖动事件 | string | - | "a, button"|
| drag-allow-from| 哪些元素应该触发元素的拖动事件【如果为null，则可以通过item的任何元素（不包括dragIgnoreFrom）进行拖动。】 | string | - | null |
| preserve-aspect-ratio | 在调整大小时是否保留其纵横比。 | boolean | - | false |
| drag-option | interact.js draggable配置  | object | - | {} |
| resize-option| interact.js resizable配置 | object | - | {} |


## Grid Layout 事件
| 名称     | 说明                   | 回调参数 |
|:---------|:---------------------|:-----------------------------------------------|
| layout-created | 组件实例创建完成后触发 | `(newLayout: Array<LayoutItem>) => void` |
| layout-before-mount | 组件挂载完成前触发 | `(newLayout: Array<LayoutItem>) => void` |
| layout-mounted | 组件挂载完成后触发 | `(newLayout: Array<LayoutItem>) => void` |
| layout-ready | 生命周期中所有操作完成后触发 | `(newLayout: Array<LayoutItem>) => void` |
| layout-updated | 每次布局完成更新并重新计算所有网格项的位置时触发 | `(newLayout: Array<LayoutItem>) => void` |
| breakpoint-changed | breakpoints改变时触发 | `(newBreakpoints: string, newLayout: Array<LayoutItem>) => void` |

## Grid Item 事件
| 名称     | 说明                   | 回调参数 |
| :------- | :--------------------- | :---------------------------- |
| resize | 缩放时触发 | `(i, newH, newW, newHPx, newWPx) => void` |
| resized | 缩放完成后触发 | `(i, newH, newW, newHPx, newWPx) => void` |
| move | 拖动时触发 | `(i, newX, newY) => void` |
| moved | 拖动完成后触发 | `(i, newX, newY) => void` |
| container-resized | 网格项/布局容器更改大小时触发 | `(i, newH, newW, newHPx, newWPx) => void` |



