## Tag 属性参数

| 参数            | 说明                                       | 类型           | 可选值                      | 默认值 |示例  |
| :-------------- | :----------------------------------------- | -------------- | :-------------------------- | ------ | ------ |
| size            | 标签大小                                   | string         | large/default/small         |        |✅    |
| type            | 标签类型                                   | string         | success/info/warning/danger | -      |✅    |
| effect          | 标签主题                                   | string         | dark/light/plain            | light  |✅    |
| icon            | 标签图标                                   | string         | -                           | -      |✅    |
| closable        | 设置关闭图标                               | boolean        | true/false                  | false  |✅    |
| icon-float      | 标签图标方位                               | string         | left/right                  | right  |✅    |
| color           | 文字颜色                                   | string         | -                           | -      |✅    |
| bg-color        | 背景颜色                                   | string         | -                           | -      |✅    |
| b-color         | 边框颜色                                   | string         | -                           | -      |✅    |
| width           | 标签宽度                                   | number         | -                           | -      |✅    |
| tip             | 标签提示，为 true 时，提示信息为标签文字， | string/boolean | -                           | -      |✅    |
| text            | 标签文字，可通过默认插槽指定               | string         | -                           | -      |✅    |
| data            | 标签数据                                   | object         | -                           | -      |✅    |
| label-key       | 标签展示信息字段                           | array/string   | -                           | -      |✅    |
| label-separator | label-key 为数组时的拼接符                 | string         | -                           | -      |✅    |
| hit             | 是否有边框描边                             | boolean        | -                           | false  |✅    |
| round             | Tag 是否为圆形                             | boolean        | -                           | false  |✅    |
| marker <VersionTag>V4.3.0</VersionTag>            | Tag 是否为标记型                             | boolean        | -                           | false  |✅    |

## Tag 事件

| 名称       | 说明                                     | 回调参数 |示例  |
| :--------- | :--------------------------------------- | :------- |:------- |
| click      | 点击 tag 时触发的事件                    | data     |✅    |
| icon-click | 点击 tag 时触发的事件                    | data     |✅    |
| close      | 当设置了 closable 时点击 icon 触发的事件 | data     |✅    |

## CheckTag 属性

| 参数    | 说明     | 类型    | 可选值     | 默认值 |示例  |
| :------ | :------- | ------- | :--------- | ------ |------- |
| checked | 是否选中 | boolean | true/false | -      |✅    |

## CheckTag 事件

| 名称   | 说明                        | 回调参数 |示例  |
| :----- | :-------------------------- | :------- |------- |
| change | 点击 Check Tag 时触发的事件 | checked  |✅    |