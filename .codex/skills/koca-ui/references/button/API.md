## Button 属性

| 属性           | 说明| 类型               | 可选值   | 默认值  | 示例  |
| ---------------- | -----------------| ------------------ | --------------- | ------- | ------- |
| size           | 尺寸| string             | large / default /small        | default      |✅    |
| type           | 类型| string             | primary / success / warning / danger / info / text（<DeprecatedTag /> ） | primary       |✅    |
| variant          | 边框类型  | string             | base /dashed/outline     | base       |✅    |
| shape          | 形状| string             | rectangle / round / circle    | —       |✅    |
| plain          | 是否为朴素按钮           | boolean            | —        | false   |✅    |
| block          | 是否为长按钮          | boolean            | —        | false   |✅    |
| loading        | 是否为加载中按钮         | boolean            | —        | false   |✅    |
| loading-icon   | 自定义加载中图标         | string / Component | —        | Loading |✅    |
| disabled       | 是否为禁用状态           | boolean            | —        | false   |✅    |
| icon           | 自定义图标               | string / Component | —        | —       |✅    |
| iconFloat      | 自定义图标               | string             | left/right                    | left    |✅    |
| visible        | 是否可见                 | boolean            | -        | true    |✅    |
| autofocus      | 原生 `autofocus` 属性    | boolean            | —        | false   |❌   |
| native-type    | 原生 `type` 属性         | string             | button / submit / reset       | button  |❌|
| auto-insert-space        | 自动在两个中文字符之间插入空格     | boolean            || -       |✅    |
| stop-click     | 点击事件是否停止冒泡     | boolean            | -        | true    |✅    |
| wait           | click 事件连续触发的最小间隔时间（毫秒）                | number             | -        | 500     |✅    |
| debounce       | click 事件防抖的延迟时间（毫秒）   | number/string      ||         |✅    |
| tip            | 标签提示，为 true 时，提示信息为按钮文字                | string/boolean     | -        | -       |✅    |
| data           | 按钮关联数据             | obj                | -        | -       |✅    |
| width          | 自定义按钮宽度           | string / number    | -        | -       |✅    |
| text           | 按钮内容 / 是否为文字按钮| string / boolean   | -        | false   |✅    |
| bg             | 是否显示文字按钮背景颜色 | boolean            | -        | false   |✅    |
| link           | 是否为链接按钮           | boolean            | -        | false   |✅    |
| color          | 自定义按钮颜色, 并自动计算 hover 和 active 触发后的颜色 | string             | -        | -       |✅    |
| permission-id| 权限ID                   | string             | -        | -       |✅    |
| auth-by-text | 权限校验方式             | boolean            | -        | false   |✅    |
| enable-event-modifiers | 事件参数顺序             | boolean            | -        | false   |✅    |
| round<DeprecatedTag />   | 是否为圆角按钮           | boolean            | —        | false   |❌|
| circle<DeprecatedTag />  | 是否为圆形按钮           | boolean            | —        | false   |❌|
| rectangle<DeprecatedTag />                    | 是否为方形按钮           | boolean            | —        | false   |❌|
| is-text<DeprecatedTag /> | 是否为文字按钮           | boolean            | -        | false   |❌|
| no-permission <VersionTag>V4.7.0</VersionTag> | 按钮没有权限时的展示方式 | string             | disabled / none               | none    |❌|
| use-wave<VersionTag>V5.0.0</VersionTag>       | 按钮动画效果的开关       | boolean            | -        | true    |❌|


## Button 事件

| 名称  | 说明                   | 回调参数         |
| :---- | :--------------------- | :------------------------------------ |
| click | 点击 按钮 时触发的事件 | 绑定的数据`data`, 点击事件对象`event` |❌|

## Button 插槽

| 插槽名  | 说明   |
| ------- | --------------------------- |
| —       | 自定义默认内容              |
| loading | 自定义加载中组件            |❌|
| icon    | customize loading component |❌|

## Button-Group 属性

| 属性        | 说明             | 类型    | 可选值                | 默认值 |
| ------------------------------------------ | ----------------------------------------------- | ------- | --------------------- | ------ |
| size        | 用于控制该按钮组内按钮的大小                    | string  | same as button's size | —      |✅    |
| type        | 用于控制该按钮组内按钮的类型                    | string  | same as button's type | —      |✅    |
| wrap        | 按钮是否换行     | boolean |  | false  |✅    |
| merge       | 按钮是否合并，wrap 为 false 时有效              | boolean |  | false  |✅    |
| btns        | 按钮数组,为 button 属性参数构造的对象组成的数组 | array   | -| -      |✅    |
| data        | 按钮绑定数据，注意：按钮组绑定同一个数据对象。  | object  | -| -      |✅    |
| display-num<VersionTag>V4.4.0</VersionTag> | 平铺按钮的数量，超出的按钮将会被收起            | number  | -| -      |✅    |

## Button-Group 插槽

| 插槽名 | 说明             | 子标签 |
| ------ | ---------------- | ------ |
| -      | 自定义按钮组内容 | Button |
