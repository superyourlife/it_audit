### 属性参数

| 参数 | 说明 | 类型 | 可选值 | 默认值 |
|:----|:----|----|:----|----|
| v-model/model-value | 组件的值 | string/array/number | - | - |
| prop | form表单中使用时，绑定form中model的key | string | - | - |
| size | 显示尺寸 | string | large/default/small | default |
| fill <VersionTag>V4.7.0</VersionTag> | 填充型下拉框 | boolean | - | false |
| tips | 提示信息 | string / object | 类型为对象时可配置tooltips 组件属性 | - |
| dict | 数据字典构造选项值，支持配置`include` `exclude` | string | - | - |
| width | 输入框宽度 | string/number | - | - |
| disabled | 是否禁用 | boolean | - | false |
| readonly <VersionTag>V5.1.0</VersionTag> | 是否只读 | boolean | - | false |
| placeholder | 文字提示 | string | - | - |
| options | 选项列表 | array | - | [] |
| show-option-tip<VersionTag>V6.1.0</VersionTag> | 是否显示选项的提示信息 | boolean | - | true |
| clearable | 单选时是否可清空选项 | boolean | - | true |
| label-key | 展示label的key ["value", "label"] | string/array | - | label |
| format-label-key<VersionTag>V6.2.0</VersionTag> | 展示label的key | Function`(data: { labelKey: string, valueKey: string }) => string`  | - |  |
| value-key | 作为 value 唯一标识的键名，绑定值为对象类型时必填 | string | - | value |
| disabled-key | 获取单个选项禁用的key | string | - | disabled |
| label-separator | 选项展示信息分隔符 | string | - | '-' |
| show-value-label<VersionTag>V6.2.0</VersionTag> | 选项展示信息是否同时展示value和label | boolean | - | false |
| is-multiple-string-value | 多选时绑定值是否由数组转变为以逗号分隔的字符串 | boolean | - | false |
| all-tags-tooltip | 多选时鼠标滑入是否展示所有选中值 | boolean | - | false |
| tags-tooltip-max-width | 鼠标滑入选中项时，显示所有选中标签容器的最大宽度，`all-tags-tooltip`开启时生效 | string | - |  |
| tags-tooltip-max-height | 鼠标滑入选中项时，显示所有选中标签容器的最大高度，`all-tags-tooltip`开启时生效 | string | - | 120px |
| tag-tooltip-popper-options | 鼠标滑入选中项时，显示所有选中标签容器（popover）的属性配置，`all-tags-tooltip`开启时生效 | object | - |  |
| collapse-tags | 多选时是否将选中值按文字的形式展示 | boolean | - | false |
| collapse-tags-tooltip | 当鼠标悬停于折叠标签的文本时，是否显示所有选中的标签。 要使用此属性，`collapse-tags`属性必须设定为 true | boolean | true / false | false |
| max-collapse-tags | 需要显示的 Tag 的最大数量 只有当`collapse-tags`设置为 true 时才会生效 | number | - | 1 |
| adaptive-tags | 多选时展示的tag数量是否自适应select宽度 | boolean | - | false |
| load-filter | 过滤选项，从源数据中只展示部分选项 | string, array, Function | - | null |
| multiple | 是否多选 | boolean | - | false |
| multiple-limit | 多选时 最多选中的个数，0-不限制 | number | - | 0 |
| show-option-checkbox | 多选时是否显示多选框 | boolean | - | true |
| check-all-mode | 点击全选按钮时是全选所有选项还是全选筛选后的选项 | string | all/filtered | all |
| inverse-mode | 点击反选按钮时是反选所有选项还是反选筛选后的选项 | string | all/filtered | all |
| check-top<VersionTag>5.4.0</VersionTag> | 再次展开下拉面板时，选中项是否置顶显示 | boolean | - | true |
| name | select input的name属性 | string | - | - |
| effect | Tooltip 主题，内置了 `dark` / `light` 两种 | string | dark/light | light |
| autocomplete | Select 输入框的原生 autocomplete 属性 | string | - | off |
| filterable | Select 组件是否可筛选 | boolean | - | false |
| filter-method | 自定义过滤方法，默认是通过`labelKey`指定的值过滤 | Function | - | null |
| options-filterable | 是否开启面板内搜索框 | boolean | - | false |
| options-input-props | 面板内搜索框属性 | object | 可配置el-input组件属性 | - |
| allow-create | 是否允许用户创建新条目， 只有当 `filterable` 设置为 true 时才会生效。 | boolean | - | false |
| remote | 是否为远程搜索 | boolean | - | false |
| remote-method | 自定义远程搜索方法 | Function | - | - |
| remote-delay | 远程搜索延迟时间（单位：ms） | number | - | 0 |
| loading | 是否加载状态 | boolean | - | false |
| loading-text | 加载中显示文本 | string | - | 加载中 |
| no-match-text | 无匹配数据显示文本 | string | - | 无匹配数据 |
| no-data-text | 无数据显示文本 | string | - | 无数据 |
| popper-class | 选择器下拉菜单的自定义类名 | string | - | - |
| reserve-keyword | 当 `multiple` 和 `filter`被设置为 true 时，是否在选中一个选项后保留当前的搜索关键词 | boolean | - | true |
| default-first-option | 在输入框按下回车，选择第一个匹配项。需配合 `filterable` 或 `remote` 使用 | boolean | - | false |
| teleported | 该下拉菜单是否使用teleport插入body元素 | boolean | - | true |
| persistent | 当下拉选择器未被激活并且`persistent`设置为`false`，选择器会被删除。 | boolean | - | true |
| automatic-dropdown | 对于不可搜索的 Select，是否在输入框获得焦点后自动弹出选项菜单，需配合`focus-dropdown`使用 | boolean | - | false |
| focus-dropdown | 对于所有的 Select，是否在输入框获得焦点后自动弹出选项菜单，需配合`automatic-dropdown`使用 | boolean | - | true |
| fit-input-width | 下拉框的宽度是否与输入相同 | boolean | - | false |
| clear-icon | 自定义清除图标组件 | string / Component | - | CircleClose |
| suffix-icon | 自定义后缀图标组件 | string / Component | - | ArrowDown |
| tag-type | 标签类型 | string | success/info/warning/danger | info |
| auto-width        | 自适应内容的长度 | boolean | - | false    |
| auto-select | 下拉框初始化时，是否默认选中第一个选项。 | boolean |  | false |
| optionsWidth | 下拉选择框的宽度 | number | - | - |
| optionsMaxWidth | 下拉选择框的最大宽度 | number | - | - |
| validate-event | 是否触发表单验证 | boolean | - | true |
| show-validate-state<VersionTag>6.2.0</VersionTag> | 是否显示校验状态图标 | boolean | - | true |
| use-virtual | 是否支持大数据 | boolean | - | false |
| virtual-props<VersionTag>6.2.0</VersionTag> | 大数据模式下配置属性 | object | - |  |
| height | 下拉菜单的高度，每一个子选项的高度是 34px | number | - | 170 |
| scrollbar-always-on | 是否总是展示滚动条 | boolean | - | false |
| check-all | 是否启用全选、反选 | boolean | - | false |
| check-all-btn-position | 可配置按钮组处于`top/bottom`位置 | string | - | bottom |
| always-show-total<VersionTag>5.3.0</VersionTag> | 开启全选时，显示的总数是所有选项的总数还是当前过滤后选项的总数 | boolean | - | true |
| check-all-threshold<VersionTag>5.3.0</VersionTag>         | 设置当超过多少个选项时显示全选反选按钮| number |            -            | 0 (默认值为0不显示)     |
| show-option-value | 下拉框的option右侧显示value | boolean | - | false |
| format-select-option | 自定义下拉框选项的内容 | Function | - | undefined |
|  |  |  |  |  |
| show-panel-expand<VersionTag>5.3.0</VersionTag> | 是否开启下拉面板双列模式 | boolean | - | false |
| default-panel-expand<VersionTag>5.3.0</VersionTag> | 下拉面板双列模式是否默认展开两列 | boolean | - | false |
| show-panel-expand-search<VersionTag>6.2.0</VersionTag> | 下拉面板双列模式是否开启搜索 | boolean | - | true |
| variant<VersionTag>5.0.1</VersionTag>         | form 外观| string | default/fill/underlined                       | 'default'      |

### Select 插槽

| 插槽名 | 说明 | 子标签 |
|:---|:---|:---|
| - | Option 组件列表 | Option Group / Option |
| customOption | 自定义单个选项渲染 | — |
| prefix | Select 组件头部内容 | — |
| suffix | Select 组件尾部内容 | — |
| empty | 无选项时的列表 | — |

### 事件

| 名称 | 说明 | 回调参数 |
|:---|:---|:---|
| change | 值改变时触发 | (value) |
| blur | 在 Input 失去焦点时触发 | (event) |
| focus | 在 Input 获得焦点时触发 | (event) |
| remove-tag | 多选模式下移除tag时触发 | 移除的tag值 |
| clear | 在点击由 `clearable` 属性生成的清空按钮时触发 | - |
| visible-change | 下拉框出现/隐藏时触发，出现时参数为true，隐藏时为false | - |

### Option Group属性

| 参数 | 说明 | 类型 | 可选值 | 默认值 |
|:----|:----|----|:----|----|
| label | 分组的组名 | string | - | - |
| disabled | 是否将该分组下所有选项置为禁用 | boolean | - | false |

### Option Group插槽

| 插槽名 | 说明 | 子标签 |
|:---|:---|:---|
| - | 自定义默认内容 | Option |

### Option属性

| 参数 | 说明 | 类型 | 可选值 | 默认值 |
|:----|:----|----|:----|----|
| value | 选项的值 | string / number / boolean / object  | - | - |
| label | 分组的组名 | string | - | - |
| disabled | 是否将该分组下所有选项置为禁用 | boolean | - | false |

### Option插槽

| 插槽名 | 说明 |
|:---|:---|
| - | 自定义默认内容 |

### Select方法

| 方法名 | 说明 | 参数 |
|:---|:---|:---|
| focus | 使选择器的输入框获取焦点 | - |
| blur | 使选择器的输入框失去焦点，并隐藏下拉框 | - |
