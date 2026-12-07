## 属性

| 属性名         | 说明                                    | 类型   | 可选值 | 默认值                                                    |
| -------------- | --------------------------------------- | ------ | ------ | --------------------------------------------------------- |
| pdf-url        | 预览 PDF 文件的绝对路径                 | String | -      | -                                                         |
| pdf-name       | 预览 PDF 的标题                         | String | -      | -                                                         |
| c-map-url      | 加载PDF字体的文件夹地址                 | String | -      | `https://cdn.jsdelivr.net/npm/pdfjs-dist@3.10.111/cmaps/` |
| pre-c-map-list | 预加载的字体文件（从cMapUrl地址中加载） | Array  |        | `["UniGB-UCS2-H.bcmap","'Adobe-GB1-UCS2.bcmap'"]`         |



## 方法

| 方法名                                  | 说明                      | 参数   |
| --------------------------------------- | ------------------------- | ------ |
| loadPdf <VersionTag>V4.7.0</VersionTag> | 加载pdf，传入一个文件路径 | pdfUrl |

