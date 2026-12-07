# 流程表单移动端适配说明

## 流程表单

在设计流程表单后，点击预览，默认展示PC端样式，点击右上角手机图标可切换查看移动端样式。

若需要单独嵌入移动端流程表单，可使用移动端流程链接，形如：/mobile.html?page=FLOW_FORM。实际示例地址：http://10.210.5.13:4001/mobile.html?page=FLOW_FORM&title=projectRestart-%E9%A1%B9%E7%9B%AE%E9%87%8D%E5%90%AF%E6%B5%81%E7%A8%8B-%E7%B3%BB%E7%BB%9F%E8%BF%90%E7%BB%B4-2025-07-03%2013:27:01&id=592ff5b9-57ce-11f0-8e78-525400eb0bcb&processInstanceId=58eea6c6-57ce-11f0-8e78-525400eb0bcb

## 流程处理

移动端流程支持发起流程、待办流程处理、已办流程、发起的流程、抄送流程，通过/mobile.html链接配合不同page参数进行跳转。

page参数分别为：PROCESS_START、PROCESS_TODO、PROCESS_APPLY、PROCESS_HAVE_DONE、PROCESS_CC。

如果您熟悉PC端流程表单相关功能，将PC端链接的/card.html换为/mobile.html即可。

这些页面涉及的操作和PC端一致，只是页面样式做了移动端适配。

示例：http://10.210.5.13:4001/mobile.html?page=PROCESS_TODO&title=projectRestart-%E9%A1%B9%E7%9B%AE%E9%87%8D%E5%90%AF%E6%B5%81%E7%A8%8B-%E7%B3%BB%E7%BB%9F%E8%BF%90%E7%BB%B4-2025-07-03%2013:27:01&id=592ff5b9-57ce-11f0-8e78-525400eb0bcb&processInstanceId=58eea6c6-57ce-11f0-8e78-525400eb0bcb

## 自定义组件

在设计流程表单时使用了PC端自定义组件，如果有同名的自定义移动端组件，则在移动端查看表单时会自动映射为移动端的组件。添加自定义移动端组件方式如下：

在/src/projects/admin-workflow-new/form-extends/mobile/components/custom目录下加入与PC端组件同名的移动端组件，组件规范为：组件名作为文件夹，入口为其下的index.tsx文件。参考hello-world组件。

> [!注意事项]
>
> KOCA脚手架工具在升级模块时，同名文件会覆盖，所以项目上有新的自定义组件时应尽量按照规范在对应位置新增，不应修改框架提供的逻辑。如确实需要修改某些逻辑，可以给对应模块提需求进行处理。

## 自定义文件上传下载

移动端文件上传与下载与PC端有较大差异，如果是单纯的H5页面在浏览器中打开，则和PC端逻辑一致；但如果被嵌入到第三方应用中，则很可能需要依赖三方应用提供的文件机制，所以移动端在流程审批时可以指定供应商。

如果此时想要自定义供应商的上传下载方法，则可以在/src/projects/admin-workflow-new/form-extends/mobile/file-providers/custom下添加不同的供应商实现方式。

例如：想要在企业微信环境下实现一个自定义方案，则可以在/src/projects/admin-workflow-new/form-extends/mobile/file-providers/custom目录下添加workWeixin.ts，然后继承../file中的File抽象类，在对应的方法中实现自己的逻辑即可。

建议可以参考custom/test.ts文件，结合File抽象类中的说明进行处理。

正常的移动端审批链接如：http://10.210.5.13:4001/mobile.html?page=PROCESS_TODO&title=projectRestart-%E9%A1%B9%E7%9B%AE%E9%87%8D%E5%90%AF%E6%B5%81%E7%A8%8B-%E7%B3%BB%E7%BB%9F%E8%BF%90%E7%BB%B4-2025-07-03%2013:27:01&id=592ff5b9-57ce-11f0-8e78-525400eb0bcb&processInstanceId=58eea6c6-57ce-11f0-8e78-525400eb0bcb

如果按上述方式添加了自定义的供应商方法，如：添加了workWeixin.ts，则在链接参数上添加provider=WorkWeixin，即：http://10.210.5.13:4001/mobile.html?page=PROCESS_TODO&title=projectRestart-%E9%A1%B9%E7%9B%AE%E9%87%8D%E5%90%AF%E6%B5%81%E7%A8%8B-%E7%B3%BB%E7%BB%9F%E8%BF%90%E7%BB%B4-2025-07-03%2013:27:01&id=592ff5b9-57ce-11f0-8e78-525400eb0bcb&processInstanceId=58eea6c6-57ce-11f0-8e78-525400eb0bcb&provider=WorkWeixin，那么现在上传附件时就会使用此供应商的实现方法。
