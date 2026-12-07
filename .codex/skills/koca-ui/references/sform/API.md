## 属性

| 参数          | 说明            | 类型            | 可选值                 | 默认值   |
|------------- |---------------- |---------------- |---------------------- |-------- |
| title        | 标题           | string  |          —            |    —    |
| sub-title        | 副标题           | string  |          —            |    —    |
| style-title        | 标题的额外样式           | object  |          —            |    —    |
| style-sub-title        | 副标题的额外样式           | object  |          —            |    —    |
| model        | 需要展示的值           | object  |          —            |    —    |
| items        | 列项的对象数组,具体配置参考items属性参数           | array  |          —            |    —    |
| inline        | 是否同一行展示           | boolean  |          —            |    true    |
| label-position        | label展示方向           | string  |          left, right, center            |    right    |
| label-suffix        | label的统一后缀           | string  |          —            |    —    |
| item-width        | 列项的宽          | string,number  |          —            |    250    |
| label-width        | 列项label宽度          | string,number  |          —            |    80    |
| value-width        | 列项value宽度           | string,number  |          —            |    -    |
| style-item        | 列项样式，可以是style形式的object，也可以是函数，返回style形式的object        | object,function  |       —          |    -    |
| style-label        | 列项的label样式，可以是style形式的object，也可以是函数，返回style形式的object      | object,function  |      —          |    -    |
| style-value        | 列项的值样式，可以是style形式的object，也可以是函数，返回style形式的object       | object,function  |       —            |    -    |
| btns        | 按钮对象数组,具体配置参考[button组件属性参数](button)           | array  |          —            |    —    |
| btns-inline        | 按钮是否以行内模式展示           | boolean  |          —            |    false    |
| btns-align        | 按钮的方向           | string  |      left, right, center           |    center    |
| field-arr        | 列项分组展示           | array  |          —            |    —    |
| show-overflow-tooltip        | 文本超出是否tooltip显示           | boolean  |          true,false            |    true    |
| grid        | 表格风格           | boolean /object  |          true,false,{borderColor:''}           |    false    |

## items属性参数

| 参数          | 说明            | 类型            | 可选值                 | 默认值   |
|------------- |---------------- |---------------- |---------------------- |-------- |
| visible | 当前列项是否展示 | boolean  | - | true |
| dict | 字典项,根据字典进行翻译 | string  | - | - |
| prop | 列项的值的key | string | - | - |
| label | 列项显示label | string | - | - |
| wrap | 当前展示项时候换行显示 | boolean | - | false |
| colspan | 当前展示项所占的列数 | number | - | 1 |
| itemWidth | 列项的宽,不设置时取sform中的itemWidth | string,number | - | - |
| labelWidth | 列项label宽度,不设置时取sform中的labelWidth | string,number  | - | - |
| valueWidth | 列项value宽度,不设置时取sform中的valueWidth | string,number  | - | - |
| styleItem | 列项样式，不设置时取sform中的styleItem | object,function  | - | - |
| styleLabel | 列项的label样式，不设置时取sform中的styleLabel | object,function  | - | - |
| styleValue | 列项的值样式，不设置时取sform中的styleValue | object,function  | - | - |
| renderLabel | label的自定义渲染方式,通过createElement方法构造展示内容 | function(h,val,item)  | - | - |
| renderValue | value的自定义渲染方式,通过createElement方法构造展示内容 | function(h,val,item)  | - |  - |
| formatter | value的文本展示自定义方法，返回字符串，展示为value | function(val,item,model)  | - | - |
| isHtml | val值，或者formatter返回的值，当做html元素展示，会进行dom元素转化 | boolean  | - | true |
| options | 选项数组 | array | - | - |
| valueKey | 选项值 | string | - | value |
| labelKey | 展示值label | string | - | label |