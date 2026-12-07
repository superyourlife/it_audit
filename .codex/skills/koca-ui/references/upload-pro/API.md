## 属性参数

| 参数 | 说明 | 类型 | 可选值 | 默认值 |
|:---|:---|---|:---|---|
| socket-connect-url | 连接 WebSocket 的 url | string | - | - |
| socket-progress-url | STOMP客户端订阅(Subscribe)的地址(destination) | string | - | - |
| width | 组件宽度 | string | - | 240px |
| batchNum | WebSocket 订阅 导入数据批次号，默认生成随机数 | string | - | - |
| bizServiceBeanId | 业务处理类的beanId | string | - | - |
| templateId | 通用导入配置模板id | string | - | - |
| importerType | 文件导入器类型 | string | - | - |
| bizParamStr | 业务参数 | string | - | - |
| onSocketSuccess | 自定义 WebSocket 订阅成功处理方法 | function | - | - |
| onSocketMessage | 自定义进度消息处理方法 | function | - | - |
| isReconnect | 是否重连 WebSocket | boolean | - | true |
| maxReconNum | 最大重连 WebSocket次数,设置为-1可无限重连 | number | - | 3 |

## 方法

| 方法名 | 说明 | 参数 |
|:---|:---|:---|
| initWebsocket | 建立 WebSocket 连接 | url |
| reconnect | 尝试重新连接 WebSocket | url |
| disconnect | 断开 WebSocket 连接 | - |
| sendMessage | 发送消息 | url, header, param = {} |
| getMessage | 获取消息 | url, callback |

## 上传属性参数

| 参数             | 说明              | 类型       | 可选值                    | 默认值 |
| :--------------- | :----------------------------------------------------------- | :--------------------------------- | :------------------------ | :----- |
| action           | 必选参数，上传的地址                 | string     | - | -      |
| headers          | 设置上传的请求头部                   | object     | - | -      |
| multiple         | 是否支持多选文件  | boolean    | - | -      |
| data             | 上传时附带的额外参数                 | object     | - | -      |
| name             | 上传的文件字段名  | string     | - | file   |
| with-credentials | 支持发送 cookie 凭证信息             | boolean    | - | false  |
| show-file-list   | 是否显示已上传文件列表               | boolean    | - | true   |
| drag             | 是否启用拖拽上传  | boolean    | - | false  |
| accept           | 接受上传的文件类型（thumbnail-mode 模式下此参数无效） | string     | - | -      |
| on-preview       | 点击文件列表中已上传的文件时的钩子   | function(file)                     | - | -      |
| on-remove        | 文件列表移除文件时的钩子             | function(file, fileList)           | - | -      |
| on-success       | 文件上传成功时的钩子                 | function(response, file, fileList) | - | -      |
| on-error         | 文件上传失败时的钩子                 | function(err, file, fileList)      | - | -      |
| on-progress      | 文件上传时的钩子  | function(event, file, fileList)    | - | -      |
| on-change        | 文件状态改变时的钩子，添加文件、上传成功和上传失败时都会被调用 | function(file, fileList)           | - | -      |
| before-upload    | 上传文件之前的钩子，参数为上传的文件，若返回 false 或者返回 Promise 且被 reject，则停止上传。 | function(file)                     | - | -      |
| before-remove    | 删除文件之前的钩子，参数为上传的文件和文件列表，若返回 false 或者返回 Promise 且被 reject，则停止删除。 | function(file, fileList)           | - | -      |
| list-type        | 文件列表的类型    | string     | text/picture/picture-card | text   |
| auto-upload      | 是否在选取文件后立即进行上传         | boolean    | - | true   |
| file-list        | 上传的文件列表, 例如: [{name: 'food.jpg', url: 'https://xxx.cdn.com/xxx.jpg'}] | array      | - | []     |
| http-request     | 覆盖默认的上传行为，可以自定义上传的实现                     | function   | - | -      |
| disabled         | 是否禁用          | boolean    | - | false  |
| limit            | 最大允许上传个数 | number | - | -      |
| on-exceed        | 文件超出个数限制时的钩子             | function(files, fileList)          | - | -      |
| allowDownload | 允许下载文件 | boolean | - | false |
| download      | 自定义文件下载方法              | function(file) | - | -      |
| onDownloadSuccess      | 文件下载成功时的钩子              | function(res, file) | - | -      |

## 进度条相关属性参数

| 参数 | 说明 | 类型 | 可选值 | 默认值 |
|:---|:---|---|:---|---|
| **percentage** | **百分比（必填）** | number | 0-100 | 0 |
| progress-status | 进度条当前状态 | string | success/exception/warning | - |
| progress-type | 进度条类型 | string | line/circle/dashboard | line |
| progress-stroke-width | 进度条的宽度，单位 px | number | - | 6 |
| progress-show-text | 是否显示进度条文字内容 | boolean | - | true |
| progress-text-inside | 进度条显示文字内置在进度条内（只在 type=line 时可用） | boolean | - | false |
| progress-color | 进度条背景色（会覆盖 status 状态颜色） | string/function/array | - | - |
| progress-width | 环形进度条画布宽度（只在 type 为 circle 或 dashboard 时可用） | number | | 126 |
| progress-format | 自定义进度条文字内容 | function | - | null |

## Slot

| 参数             | 说明              |
| :--------------- | :----------------------------------------------------------- |
| trigger           | 触发文件选择框的内容                 |
| tip           | 提示说明文字                 |
| progress           | 进度条显示内容                 |
