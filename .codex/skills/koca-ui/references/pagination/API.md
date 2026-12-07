
## Attributes

| 参数               | 说明                                                     | 类型              | 可选值      | 默认值 |
|--------------------|----------------------------------------------------------|-------------------|-------------|--------|
| small | 是否使用小型分页样式 | boolean | — | false |
| background | 是否为分页按钮添加背景色 | boolean | — | false |
| page-size | 每页显示条目个数，支持 v-model 双向绑定 | number | — | 10 |
| default-page-size | 每页显示条目数的初始值 | number | — | — |
| total | 总条目数 | number | — | — |
| page-count | 总页数，total 和 page-count 设置任意一个就可以达到显示页码的功能；如果要支持 page-sizes 的更改，则需要使用 total 属性 | Number | — | — |
| pager-count | 页码按钮的数量，当总页数超过该值时会折叠 | number | 5 ≤ x ≤ 21 的奇数 | 7 |
| current-page | 当前页数，支持 v-model 双向绑定 | number | — | 1 |
| default-current-page | 当前页数的初始值 | number | — | — |
| layout | 组件布局，子组件名用逗号分隔| String | `sizes`, `prev`, `pager`, `next`, `jumper`, `->`, `total`, `slot` | 'prev, pager, next, jumper, ->, total'  |
| page-sizes | 每页显示个数选择器的选项设置 | number[] | — |  [10, 20, 30, 40, 50, 100] |
| popper-class | 每页显示个数选择器的下拉框类名 | string | — | — |
| prev-text | 替代图标显示的上一页文字 | string | — | — |
| next-text | 替代图标显示的下一页文字 | string | — | — |
| disabled | 是否禁用 | boolean | — | false |
| hide-on-single-page | 只有一页时是否隐藏 | boolean | — | - |
| size <VersionTag>V5.0.0</VersionTag> | 分页器尺寸 | string | large/default/small | - |

> **WARNING**
>
>
> 我们现在会检查一些不合理的用法，如果发现分页器未显示，可以核对是否违反以下情形：
>
> 1. `total` 和 `page-count` 必须传一个，不然组件无法判断总页数；优先使用 `page-count`;
>
> 2. 如果传入了 `current-page` 必须监听 `current-page` 变更的事件（`onUpdate:currentPage`）；否则分页切换不起作用；
>
> 3. 如果传入了 `page-size`，且布局包含 `page-size` 选择器（即 `layout` 包含 `sizes`），必须监听 `page-size` 变更的事件（`onUpdate:pageSize`），否则 `page-size` 切换不起作用；

## 事件

| 事件名称 | 说明 | 回调参数 |
|---------|--------|---------|
| size-change | `pageSize` 改变时会触发 | 每页条数 |
| current-change | `current-page` 改变时会触发 | 当前页 |
| prev-click | 用户点击上一页按钮改变当前页后触发 | 当前页 |
| next-click | 用户点击下一页按钮改变当前页后触发 | 当前页 |

> **WARNING**
>
>
> 以上事件不推荐使用（但由于兼容的原因仍然支持，在以后的版本中将会被删除）；如果要监听 `current-page` 和 `page-size` 的改变，使用 v-model 双向绑定是个更好的选择。

## 插槽

| name | 说明 |
|------|--------|
| — | 自定义内容，需要在 `layout` 中列出 `slot` |
