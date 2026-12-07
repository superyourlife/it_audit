
## 属性

| 参数      | 说明          | 类型      | 可选值                           | 默认值  |
|---------- |-------------- |---------- |--------------------------------  |-------- |
| action | 必选参数，上传的地址 | string | — | — |
| headers | 设置上传的请求头部 | object | — | — |
| method | 设置上传请求方法 | string | — | 'post' |
| multiple | 是否支持多选文件 | boolean | — | — |
| data | 上传时附带的额外参数 | object | — | — |
| name | 上传的文件字段名 | string | — | file |
| with-credentials | 支持发送 cookie 凭证信息 | boolean | — | false |
| show-file-list | 是否显示已上传文件列表 | boolean | — | true |
| drag | 是否启用拖拽上传 | boolean | — | false |
| accept | 接受上传的[文件类型](https://developer.mozilla.org/en-US/docs/Web/HTML/Element/input#attr-accept)（thumbnail-mode 模式下此参数无效）| string | — | — |
| on-preview | 点击文件列表中已上传的文件时的钩子 | `(uploadFile: UploadFile) => void` | — | — |
| on-remove | 文件列表移除文件时的钩子 | `(uploadFile: UploadFile, uploadFiles: UploadFiles) => void` | — | — |
| on-success | 文件上传成功时的钩子 | `(response: any, uploadFile: UploadFile, uploadFiles: UploadFiles) => void` | — | — |
| on-error | 文件上传失败时的钩子 | `(error: Error, uploadFile: UploadFile, uploadFiles: UploadFiles) => void` | — | — |
| on-progress | 文件上传时的钩子 | `(evt: UploadProgressEvent, uploadFile: UploadFile, uploadFiles: UploadFiles) => void` | — | — |
| on-change | 文件状态改变时的钩子，添加文件、上传成功和上传失败时都会被调用 | `(uploadFile: UploadFile, uploadFiles: UploadFiles) => void` | — | — |
| before-upload | 上传文件之前的钩子，参数为上传的文件，若返回 false 或者返回 Promise 且被 reject，则停止上传。 | `(rawFile: UploadRawFile) => Awaitable<void | undefined | null | boolean | File | Blob>` | — | — |
| before-remove | 删除文件之前的钩子，参数为上传的文件和文件列表，若返回 false 或者返回 Promise 且被 reject，则停止删除。| `(uploadFile: UploadFile, uploadFiles: UploadFiles) => Awaitable<boolean>` | — | — |
| list-type | 文件列表的类型 | string | text/picture/picture-card | text |
| auto-upload | 是否在选取文件后立即进行上传 | boolean | — | true |
| file-list | 上传的文件列表, 例如: [{name: 'food.jpg', url: 'https://xxx.cdn.com/xxx.jpg'}] | array | — | [] |
| http-request | 覆盖默认的上传行为，可以自定义上传的实现 | function | — | — |
| disabled | 是否禁用 | boolean | — | false |
| limit | 最大允许上传个数 |  number | — | — |
| on-exceed | 文件超出个数限制时的钩子 | `(files: File[], uploadFiles: UploadFiles) => void` | — | - |

## 插槽

| name | 说明 |
|------|--------|
| default | 触发文件选择框的内容 |
| trigger | 触发文件选择框的内容 |
| file | 缩略图模板的内容`{ file: UploadFile }` |
| tip | 提示说明文字 |

## Methods

| 方法名      | 说明          | 类型 |
|----------- |-------------- | -- |
| clearFiles | 清空已上传的文件列表（该方法不支持在 before-upload 中调用） | `(status?: Array<"ready" \| "uploading" \| "success" \| "fail">) => void` |
| abort      | 取消上传请求    | `(file: UploadFile) => void` |
| submit     | 手动上传文件列表 |  `() => void`    |
| handleStart | 手动选择文件 |  `(rawFile: UploadRawFile) => void`    |
| handleRemove | 手动移除文件。 |  `(file: UploadFile \| UploadRawFile, rawFile?: UploadRawFile) => void`    |
