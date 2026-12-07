### config属性详细配置

`config`属性用于自定义富文本编辑器的功能、布局等。默认配置如下：

```js
{
  attachment_assets_path: '/tinymce/icons/attachment-icons', // 附件上传图标目录
  paste_data_images: true, // 是否允许粘贴图片
  menubar: false, // 菜单栏配置
  // 工具栏配置
  toolbar:
    'blocks blockquote | bold italic underline strikethrough | fontsize lineheight fontfamily forecolor backcolor | alignleft aligncenter alignright alignjustify | undo redo | fullscreen | link unlink | numlist bullist | attachment emoticons image media table codesample | indent outdent | superscript subscript | removeformat |',
  toolbar_mode: 'sliding', // 工具栏溢出的按钮展示形式
  // 文本选中时展示的功能按钮
  quickbars_selection_toolbar:
    'removeformat | bold italic underline strikethrough | fontsize forecolor backcolor | fontfamily',
  // 插件配置
  plugins:
    'emoticons link autolink image media table lists fullscreen quickbars pastewordimage attachment nonbreaking codesample',
  // 右键菜单配置
  contextmenu:
    'undo redo | inserttable | cell row column deletetable',
  // 字体大小配置
  font_size_formats: '12px 14px 16px 18px',
  // 链接打开位置默认值
  link_default_target: '_blank',
  // 链接title
  link_title: false,
  // 按下tab键插入三个&nbsp;（注意：该配置生效需要nonbreaking插件）
  nonbreaking_force_tab: true,
  line_height_formats: '1 1.15 1.5 2 2.5 3',
  // 设置中文语言
  language: 'zh-Hans',
  // font-family选项配置
  font_family_formats:
    "微软雅黑='微软雅黑';宋体='宋体';黑体='黑体';仿宋='仿宋';楷体='楷体';隶书='隶书';幼圆='幼圆';华文仿宋='华文仿宋';华文楷体='华文楷体';Andale Mono=andale mono,times;Arial=arial,helvetica,sans-serif;Arial Black=arial black,avant garde;Courier New=courier new,courier;Georgia=georgia,palatino;Webdings=webdings;Wingdings=wingdings", //字体选项
  language_url: '/tinymce/langs/zh-Hans.js', // 语言文件对应根目录下的public/tinymce/langs下的文件
  content_style: "", // 自定义样式（注意：该样式不会保存到富文本内容中）
}
```


### 属性参数
| 参数      | 说明          | 类型      | 可选值                           | 默认值  |
|---------- |-------------- |---------- |--------------------------------  |-------- |
|model-value/v-model|绑定值|`string`|-|-|
|config|富文本编辑器配置项，详见[config属性详细配置](#config属性详细配置)|`object`|-|-|
|width|富文本框宽度|`string \| number`|-|`'100%'`|
|readonly|是否只读|`boolean`|-|`false`|
|disabled|是否禁用|`boolean`|-|`false`|
|autofocus|是否自动聚焦|`boolean`|-|`false`|
|placeholder|富文本编辑器的placeholder|`string`|-|-|
|in-wrapper|word转换成html是否生成容器包裹文档内容|`string`|-|false|

### 事件
| 名称 | 说明 | 回调参数 |
| --- | ---| ----------------|
| init | 富文本组件初始化完成时触发 | `(editor: TinyMCE)` |
| change | 内容变化时触发 | `(content: string, editor: TinyMCE)` |
| focus | 编辑器 focus 时触发 | `(event: FocusEvent, editor: TinyMCE)` |
| blur | 编辑器 blur 时触发 | `(event: FocusEvent, editor: TinyMCE)` |
| copy | 编辑器 copy 时触发 | `(event: ClipboardEvent, editor: TinyMCE)` |
| cut | 编辑器 cut 时触发 | `(event: ClipboardEvent, editor: TinyMCE)` |
| paste | 编辑器 paste 时触发 | `(event: ClipboardEvent, editor: TinyMCE)` |
| contextmenu | 鼠标右键时触发 | `(event: PointerEvent, editor: TinyMCE)` |
| click | 编辑器 click 时触发 | `(event: PointerEvent, editor: TinyMCE)` |