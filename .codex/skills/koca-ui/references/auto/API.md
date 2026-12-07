## 属性参数

| 参数                                   | 说明                                                                                     | 类型                                                  | 可选值                                                         | 默认值       | 示例 |
| :------------------------------------- | :--------------------------------------------------------------------------------------- | ----------------------------------------------------- | :------------------------------------------------------------- | ------------ | ---- |
| model-value / v-model                  | 选中项绑定值                                                                             | string                                                | -                                                              | -            | ✅   |
| prop                                   | form 表单中时，绑定的 model 中的值                                                       | string                                                | -                                                              | -            | ✅   |
| maxlength                              | 最大输入长度                                                                             | number                                                | -                                                              | -            | ✅   |
| tips                                   | 提示信息                                                                                 | string                                                | -                                                              | -            | ✅   |
| clearable                              | 显示清除按钮                                                                             | boolean                                               | true/false                                                     | false        | ✅   |
| disabled                               | 是否禁用                                                                                 | boolean                                               | true/false                                                     | false        | ✅   |
| placeholder                            | 输入框占位文本                                                                           | string                                                | -                                                              | -            | ✅   |
| value-key                              | 输入建议对象中用于绑定响应式值的键名                                                     | string                                                | -                                                              | value        | ✅   |
| label-key                              | 输入建议对象中用于显示的键名                                                             | string                                                | -                                                              | value        | ✅   |
| debounce                               | 获取输入建议的去抖延时                                                                   | number                                                | -                                                              | 300          | ✅   |
| placement                              | 菜单弹出位置                                                                             | string                                                | top / top-start / top-end / bottom / bottom-start / bottom-end | bottom-start | ✅   |
| fetch-suggestions                      | 返回输入建议的方法，仅当你的输入建议数据 resolve 时，通过调用 callback(data:[]) 来返回它 | `(queryString: string, callback: callbackfn) => void` | -                                                              | -            | ✅   |
| popper-class                           | Autocomplete 下拉列表的类名                                                              | string                                                | -                                                              | -            | ✅   |
| trigger-on-focus                       | 是否在输入框 focus 时显示建议列表                                                        | boolean                                               | -                                                              | true         | ✅   |
| name                                   | 原生属性`name`属性                                                                       | string                                                | —                                                              | —            | ❌   |
| select-when-unmatched                  | 在输入没有任何匹配建议的情况下，按下回车是否触发 `select` 事件                           | boolean                                               | -                                                              | false        | ❌   |
| prefix-icon                            | 输入框头部图标                                                                           | string\\\|Component                                   | -                                                              | -            | ✅   |
| suffix-icon                            | 输入框尾部图标                                                                           | string\\\|Component                                   | -                                                              | -            | ✅   |
| hide-loading                           | 是否隐藏远程加载时的加载图标                                                             | boolean                                               | -                                                              | false        | ✅   |
| highlight-first-item                   | 是否默认突出显示远程搜索建议中的第一项                                                   | boolean                                               | -                                                              | false        | ❌   |
| query-url                              | 查询输入建议的接口                                                                       | string                                                | -                                                              | -            | ✅   |
| query-key                              | 通过`query-url`查询数据时，指定的 key 值                                                 | string                                                | -                                                              | -            | ❌   |
| show-label-method                      | 自定义输入建议对象显示方法                                                               | `function(item, labelKey, labelSeparater)`            | -                                                              | -            | ✅   |
| filter-method                          | 搜索框的自定义方法                                                                       | `function(query,items)`                               | -                                                              | -            | ❌   |
| popper-append-to-body<DeprecatedTag /> | 是否将下拉列表插入至 body 元素。 在下拉列表的定位出现问题时，可将该属性设置为 false      | boolean                                               | -                                                              | false        | ❌   |
| teleported                             | 是否将下拉列表元素插入 append-to 指向的元素下                                            | boolean                                               | -                                                              | true         | ❌   |
| fit-input-width                        | 下拉框的宽度是否与输入框相同                                                             | boolean                                               | -                                                              | false        | ❌   |

## 插槽

| 名称    | 说明                                              | 示例 |
| :------ | :------------------------------------------------ | ---- |
| default | 自定义输入建议的内容。 自定义标签，参数为`{item}` | ✅   |
| prefix  | 输入框头部内容                                    | ✅   |
| suffix  | 输入框尾部内容                                    | ✅   |
| prepend | 输入框前置内容，在 prefix 之前                    | ✅   |
| append  | 输入框后置内容，在 suffix 之后                    | ✅   |

## 事件

| 事件名 | 说明                   | 类型                                       | 示例 |
| :----- | :--------------------- | :----------------------------------------- | ---- |
| select | 点击选中建议项时触发   | `(item: typeof modelValue \| any) => void` | ✅   |
| input  | 输入时时触发           | `(value: string) => void`                  | ❌   |
| clear  | 清空输入框时触发       | `() => void`                               | ❌   |
| focus  | 当输入框获得焦点时触发 | `(event: FocusEvent) => void`              | ❌   |
| blur   | 当输入框失去焦点时触发 | `(event: FocusEvent) => void`              | ❌   |
| change | 组件绑定值改变时触发   | `(value: string \| number) => void`        | ✅   |

## 对外暴露的成员

| 方法名          | 说明                             | 类型                           |
| :-------------- | :------------------------------- | :----------------------------- |
| activated       | 自动补全输入框是否被激活         | Ref\<boolean\>                 |
| focus           | 使 input 获取焦点                | -                              |
| close           | 折叠建议列表                     | () => void                     |
| blur            | 使 input 失去焦点                | -                              |
| handleSelect    | 手动触发选中建议事件             | (item: any) => promise\<void\> |
| handleKeyEnter  | 手动触发键盘回车事件             | () => promise\<void\>          |
| highlight       | 在建议中高亮显示一个项目         | (itemIndex: number) => void    |
| autocompleteRef | kui-autocomplete 实例            | Ref\<KuiAutocompleteInstance\> |
| loading         | 远程获取提示内容的加载状态指示器 | Ref\<boolean\>                 |
| popperRef       | el-tooltip 组件实例              | Ref\<ElTooltipInstance\>       |
| suggestions     | 获取自动补全结果                 | Ref\<record\<string, any\>\>   |
