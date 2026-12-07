
## 属性参数

| 参数 | 说明 | 类型 | 可选值 | 默认值 |
|:----|:----|----|:----|----|
| model-value / v-model | 关闭或打开的状态 true代表打开，false代表关闭 | boolean | true/false | true |
| height | 区域高度 | string/number | - | - |
| width | 区域宽度 | string/number | - | - |
| title | 头部标题 | string | - | - |
| sub-title | 头部副标题 | string | - | - |
| closable | 是否可折叠 | boolean | true/false | false |
| is-block | 是否block块 | boolean | true/false | false |
| is-empty | 是否为空 | boolean | true/false | false |
| loading | 是否加载中 | boolean | true/false | false |
| btns | title右侧按钮 | array | - | null |
| titleBar | 左侧标题装饰，默认显示 | boolean       | true/false | true  |
| hairline | 显示底部边框，默认显示    | boolean       | true/false | true  |
| fullBorder | 头部边框是否占满     | boolean       | true/false | false |

## 事件

| 名称 | 说明 | 回调参数 |
|:---|:---|:---|
| collapse | 可折叠时,触发函数 | isCollapse |

## 插槽

| 插槽名 | 说明 |
|:----|:----|
| title | 标题插槽，自定义自己的标题 |
| title-right | 标题右侧插槽，替换右侧按钮部分 |
