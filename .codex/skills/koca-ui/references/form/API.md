## 属性参数

| 参数                    | 说明                                                                                                                                                      | 类型          | 可选值                  | 默认值 |示例|
| :---------------------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------- | :---------------------- | ------ | ------ |
| model                   | 表单数据对象                                                                                                                                              | object        | -                       | -      | ✅ |
| inline                  | 行内表单模式                                                                                                                                              | boolean       | -                       | true   | ✅ |
| size                    | 用于控制该表单内组件的尺寸                                                                                                                                | string        | large / default / small | default | ✅ |
| disabled                | 是否禁用该表单内的所有组件。若设置为 true，则表单内组件上的 disabled 属性不再生效                                                                         | boolean       | -                       | false  | ✅ |
| item-width              | 每一个展示项的宽度                                                                                                                                        | string/number | -                       | 255    | ✅ |
| label-width             | 表单域标签的宽度，例如 '50px'。作为 Form 直接子元素的 form-item 会继承该值。支持 `auto`。                                                                 | string/number | -                       | 85     | ✅ |
| label-position          | 表单域标签的位置，如果值为 left 或者 right 时，则需要设置 `label-width`                                                                                   | string        | right/left/top          | right  | ✅ |
| label-suffix            | 表单域标签的后缀                                                                                                                                          | string        | -                       | -      | ✅ |
| hide-required-asterisk  | 是否隐藏必填字段的标签旁边的红色星号                                                                                                                      | boolean       | -                       | false  | ✅ |
| show-message            | 是否显示校验错误信息                                                                                                                                      | boolean       | -                       | true   | ✅ |
| inline-message          | 是否以行内形式展示校验信息                                                                                                                                | boolean       | -                       | false  | ✅ |
| status-icon             | 是否在输入框中显示校验结果反馈图标                                                                                                                        | boolean       | -                       | false  | ✅ |
| validate-on-rule-change | 是否在 `rules` 属性改变后立即触发一次验证                                                                                                                 | boolean       | -                       | true   | ❌ |
| items                   | 多个表单对象构成的数组,对象属性参数为【kui-form-item】属性参数的所有属性和设置 mold 之后某个具体组件的参数属性                                            | array         | -                       | -      | ✅ |
| btns                    | 表单按钮对象数组,对象属性具体配置参考[Button 按钮组件](button),常见属性text,click                                                                                           | array         | -                       | -      | ✅ |
| btns-inline             | 是否行内按钮                                                                                                                                              | boolean       | -                       | false  | ✅ |
| btns-align              | 换行按钮时，按钮方位                                                                                                                                      | string        | left/center/right       | center | ✅  |
| field-arr               | 表单分组，items 存在时才可用，未分组的 item 将默认作为第一组（无标题）。`{title:分组标题,propArr:[分组prop],groupKey:[非必填：model存在子对象时候的key]}` | array[object] | -                       | center | ✅ |
| small-groups            | 表单分组，间距较小，适用于 page 等查询表单，所占空间小                                                                                                    | boolean       | -                       | false  | |
| show-anchor             | 显示分组锚点，分组存在时才生效，若无标题则锚点文本为“默认”                                                                                                | boolean       | -                       | false  | |
| form-height             | 用于配置表单区域的高度，小于内容高度出现滚动条，                                                                                                          | number/string | -                       | -      | |
| col-num                 | 栅格表单的列数                                                                                                                                            | number        | -                       | -      | ✅ |
| side-offset             | 指定最左一列左边间隔数和最右一列右边间隔数，设置 col-num 时生效                                                                                           | number        | -                       | 0      | ✅ |
| side-right-offset       | 指定最右边一列右边的间隔数，设置 col-num 时生效                                                                                                           | number        | -                       | -      | ✅ |
| col-offset              | 指定列与列之间的间隔数，设置 col-num 时生效                                                                                                               | number        | -                       | 0      | ✅ |
| gutter<VersionTag>4.5.0</VersionTag>          | 设置栅格组件kui-row的间距                                                         | number | -                       | -      | ✅ |
| preview<VersionTag>4.5.0</VersionTag>        | 表单预览模式，仅对配置items配置生效                                                         | boolean | -                       | false      | ✅ |
| preview-bg-color<VersionTag>5.0.1</VersionTag>| 表单预览模式下的背景色                                                         | string | -                       | #ffffff      | ✅ |
| hide-preview-required<VersionTag>5.0.1</VersionTag>| 表单预览模式下必填项是否隐藏                                                 | boolean | -                     | false     | ✅ |
| clearable<VersionTag>4.5.0</VersionTag>         | 默认所有表单项clearable状态，仅对配置items配置生效                                                        | boolean | -                       | false      | ✅ |
| variant<VersionTag>5.0.1</VersionTag>         | form 外观| string | default/fill/underlined                       | 'default'      | ✅ |
| show-single-line<VersionTag>5.2.0</VersionTag>         | 折叠表单是否只显示一行| boolean | -                       | false      | ❌ |

## 方法

| 方法名           | 说明                                                                                                                                                                 | 参数                                                                        |示例|
| :--------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :-------------------------------------------------------------------------- |:------ |
| validate         | 对整个表单进行校验的方法，参数为一个回调函数。该回调函数会在校验结束后被调用，并传入两个参数：是否校验成功和未通过校验的字段。若不传入回调函数，则会返回一个 promise | Function(callback: function(boolean, object))                               | ✅ |
| validateField    | 对部分表单字段进行校验的方法                                                                                                                                         | Function(props: array, callback: function(isValid, invalidFields)) | ✅ |
| resetFields      | 对整个表单进行重置，将所有字段值重置为初始值并移除校验结果                                                                                                           | -                                                                           | ✅ |
| clearValidate    | 移除表单项的校验结果。传入待移除的表单项的 prop 属性或者 prop 组成的数组，如不传则移除整个表单的校验结果                                                             | props: array                                    | ✅ |
| valid            | 表单校验                                                                                                                                                             | okCallback：成功回调，errorCallback：失败回调                               | ✅ |
| clearFields      | 清空表单的值，fields 表单数据的 key 值，不传时，清空整个表单                                                                                                         | fields:array                                                      | ✅ |
| requiredFields   | 修改必填字段，fields 表单数据的 key 值，不传时，所有输入项必填。其他的改为非必填                                                                                     | fields:array                                                       | ✅ |
| disabledFields   | 禁用某些字段，fields 表单数据的 key 值，不传时，禁用所有字段                                                                                                         | fields:array                                                       | ✅ |
| enabledFields    | 启用某些字段，fields 表单数据的 key 值，不传时，启用所有字段                                                                                                         | fields:array                                                       | ✅ |
| hideFields       | 隐藏某些字段，fields 表单数据的 key 值，不传时，隐藏所有字段                                                                                                         | fields:array                                                       | ✅ |
| showFields       | 显示某些字段，fields 表单数据的 key 值，不传时，显示所有字段                                                                                                         | fields:array                                                       | ✅ |
| getOriginalModel | model 存在子对象（即存在 groupKey）的时候，model 会加入新的结构字段，如果需要获取原始 model 结构的数据，请使用此方法获取                                             | model:object                                                                | ✅ |

## 表单【kui-form】插槽

| 插槽名               | 说明             |示例|
| :------------------- | :--------------- | ------ |
| 表单项的`prop`属性值 | 自定义表单项内容 | ✅ |

## 事件

| 名称     | 说明                   | 回调参数                                                   |示例|
| :------- | :--------------------- | :--------------------------------------------------------- | ------ |
| validate | 任一表单项被校验后触发 | 被校验的表单项 prop 值，校验是否通过，错误消息（如果存在） | ✅ |
| anchor-click     | 存在锚点时候点击锚点回调                 |参数为点击的锚点的 index   | ✅ |

## 表单项【kui-form-item】属性参数

| 参数                                  | 说明                                                         | 类型          | 可选值                           | 默认值 |示例|
| :------------------------------------ | :----------------------------------------------------------- | ------------- | :------------------------------- | ------ | ------ |
| itemVisible                           | 输入项是否显示                                               | boolean       | -                                | true   | ❌ |
| required                              | 是否必填                                                     | boolean       | -                                | false  | ✅ |
| prop                                  | 输入项绑定 form 中`model`的 key 值, 存在子对象（支持一层子对象）时候为`[parentKey].[childKey]` | string        | -                                | -      | ✅ |
| label                                 | label 标签文字                                               | string        | -                                | -      | ✅ |
| label-width                           | 表单域标签的宽度，没有传值时以 form 属性为准                 | string/number | -                                | -      | ✅ |
| item-width                            | 展示项的宽度                                                 | string/number | -                                | -      | ✅ |
| wrap                                  | 当前展示项时候换行显示                                       | boolean       | -                                | false  | ✅ |
| colspan                               | 当前展示项所占的列数                                         | number        | -                                | 1      | ✅ |
| size                                  | 用于控制该表单内组件的尺寸，没有传值时以 form 属性为准       | string        | large / default / small          | -      | ✅ |
| rules                                 | 表单验证规则。[{ valid: "numEn[1,8]" }]，{ valid: "ch[1,8]" }。详见：[校验规则](#已有校验规则) | array/object  | -                                | -      | ✅ |
| mold                                  | 输入项类型，内部会转化为对应的 kui 组件。                    | string        | input,radio,check……等 kui 组件名 | input  | ✅ |
| moldProps                             | 传入表单组件的 props。如果表单组件的属性与 form-item 组件属性冲突了，你可能需要用到这个 | object        | 表单组件的属性                   | -      | ✅ |
| render<VersionTag>5.0.1</VersionTag>  | 自定义设置渲染表单元素，参数为：(h, item) => VNode           | Function      | -                                | -      | ✅ |
| append<VersionTag>5.1.0</VersionTag>  | 表单项之后的渲染元素                                         | Object        | -                                | -      | ✅ |
| prepend<VersionTag>5.1.0</VersionTag> | 表单项之前的渲染元素                                         | Object        | -                                | -      | ✅ |

## 表单项【kui-form-item】插槽

| 插槽名 | 说明                   | 插槽作用域  |示例|
| :----- | :--------------------- | :---------- | ------ |
| -      | 表单的内容。           | —           | ✅ |
| label  | 标签文本的内容         | `{ label }` | ✅ |
| error  | 验证错误信息的显示内容 | `{ error }` | ✅ |

### 表单项控件预览参数【input/select/time/date/radio/checkbox 等】属性参数

| 参数                   | 说明                                                             | 类型     | 可选值 | 默认值 |示例|
| :--------------------- | :--------------------------------------------------------------- | -------- | :----- | ------ | ------ |
| tooltipPreview `4.5.0` | 表单预览模式是否启用超出隐藏                                     | boolean  | -      | true   | ✅ |
| renderPreview`4.5.0`   | 表单预览模式自定义数据预览                                       | Function | -      | -      | ✅ |
| precision`4.5.0`       | 表单预览模式数字千分位处理，仅对 input/number/number-format 有效 | number   | -      | -      | ✅ |
| sexPreview`4.5.0`      | 表单预览模式默认提供的数据展示,仅支持 radio-group/select         | boolean  | -      | false  | ✅ |
| preview `4.5.0`        | 表单预览模式，仅对配置 items 配置生效                            | boolean  | -      | false  | ✅ |

## 已有校验规则

| 规则        | 说明                          | 参数       | 示例            |
| :---------- | :---------------------------- | :--------- | :-------------- |
| length      | 输入字符长度校验              | param:长度 | length[1,8]     |
| pInt        | 正整数校验                    | param:长度 | pInt[1,8]       |
| npInt       | 非正整数校验                  | param:长度 | npInt[1,8]      |
| nInt        | 负整数校验                    | param:长度 | nInt[1,8]       |
| nNInt       | 非负整数校验                  | param:长度 | nNInt[1,8]      |
| int         | 整数校验                      | param:长度 | int[1,8]        |
| intRegion   | 整数范围效验                  | param:长度 | int[1,8]        |
| floatRegion | 精度范围效验                  | param:长度 | int[1,8]        |
| pFNum       | 正浮点数校验                  | param:长度 | pFNum[1,8]      |
| nFNum       | 负浮点数校验                  | param:长度 | nFNum[1,8]      |
| num         | 数字格式校验                  | param:长度 | num[1,8]        |
| num\_       | 数字+下划线格式校验           | param:长度 | num\_[1,8]      |
| en          | 英文格式校验                  | param:长度 | en[1,8]         |
| en\_        | 英文+下划线格式校验           | param:长度 | en\_[1,8]       |
| ch          | 中文格式校验                  | param:长度 | ch[1,8]         |
| ch\_        | 中文+下划线格式校验           | param:长度 | ch\_[1,8]       |
| nch         | 非中文格式校验                | param:长度 | nch[1,8]        |
| numEn       | 数字+英文格式校验             | param:长度 | numEn[1,8]      |
| numEn\_     | 数字+英文+下划线格式校验      | param:长度 | numEn\_[1,8]    |
| chEnNum     | 中文+英文+数字格式校验        | param:长度 | chEnNum[1,8]    |
| chEnNum\_   | 中文+英文+数字+下划线格式校验 | param:长度 | chEnNum\_[1,8]  |
| phone       | 手机格式校验                  | -          | phone           |
| email       | 邮箱格式校验                  | -          | email           |
| version     | 版本号的校验                  | param:长度 | version[1,8]    |
| uri         | web 资源标志符格式校验        | param:长度 | uri[1,8]        |
| datasource  | 数据源格式校验                | param:长度 | datasource[1,8] |
| idcard      | 身份证校验                    | -          | idcard          |
| url         | url 地址校验                  | param:长度 | url[1,8]        |
