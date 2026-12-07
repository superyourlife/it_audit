---
name: koca-env-config
description: KOCA TEMPLATE 项目中环境变量配置（.env）的使用方法和配置项说明。
---

## 编写指南

KOCA TEMPLATE 项目的环境变量配置位于项目根目录下的 `.env`、`.env.development`、`.env.production` 文件中。环境变量遵循 Vite 的配置规范，只有以 `VITE_` 开头的变量会被嵌入到客户端侧的包中。

### 1. 环境变量文件说明

```bash
.env                # 在所有的环境中被载入
.env.local          # 在所有的环境中被载入，但会被 git 忽略
.env.[mode]         # 只在指定的模式中被载入
.env.[mode].local   # 只在指定的模式中被载入，但会被 git 忽略
```

### 2. 访问环境变量

只有以 `VITE_` 开头的变量会被嵌入到客户端侧的包中，可以在项目代码中这样访问：

```js
console.log(import.meta.env.VITE_PORT)
```

### 3. .env 通用配置

所有环境适用：

```bash
# 开发环境时，web服务器端口号
VITE_PORT = 3100

# 网站标题 主要用于 index.html 的<title>标签显示内容
VITE_GLOB_APP_TITLE = "金证云原生平台"

# 简称，用于配置文件名字 不要出现空格、数字开头等特殊字符，
# 决定public/_app.config.js 文件内容的生成
# `__PRODUCTION__${appName || '__APP'}__CONF__`
VITE_GLOB_APP_SHORT_NAME = KOCA
```

### 4. .env.development 开发环境配置

开发环境适用：

```bash
# 是否开启mock数据，关闭时需要自行对接后台接口
VITE_USE_MOCK = false

# 资源公共路径,需要以 /开头和结尾
VITE_PUBLIC_PATH = /

# 是否删除Console.log
VITE_DROP_CONSOLE = false

# 本地开发代理，可以解决跨域及多地址代理
# 如果接口地址匹配到，则会转发到http://localhost:3000，防止本地出现跨域问题
# 可以有多个，注意多个不能换行，否则代理将会失效
VITE_PROXY = [["/api","http://10.202.63.5:7000/"],["/upload","http://localhost:3300/upload"]]

# 用于代理转发的前缀
VITE_PROXY_API_URL_PREFIX=/api
```

**注意事项：**
- `VITE_PROXY` 中的 `/api` 需要是唯一的，不要和接口有的名字冲突
- 如果你的接口是 `http://localhost:3000/api` 之类的，请考虑修改成其他前缀

### 5. .env.production 生产环境配置

生产环境适用：

```bash
# 接口地址前缀，有些系统所有接口地址都有前缀，可以在这里统一加，方便切换
VITE_PROXY_API_URL_PREFIX=
# 是否删除Console.log
VITE_DROP_CONSOLE=true
# 资源公共路径,需要以 / 开头和结尾
VITE_PUBLIC_PATH=/
# 打包是否输出gz｜br文件
# 可选: gzip | brotli | none
# 也可以有多个, 例如 'gzip'|'brotli',这样会同时生成 .gz和.br文件
VITE_BUILD_COMPRESS = 'none'
# 打包是否压缩图片
VITE_USE_IMAGEMIN = false
# 打包是否开启pwa功能
VITE_USE_PWA = false
# 是否兼容旧版浏览器。开启后打包时间会慢一倍左右。会多打出旧浏览器兼容包,且会根据浏览器兼容性自动使用相应的版本
VITE_LEGACY = false
```

### 6. 使用场景

- **开发环境配置**: 使用 `.env.development` 配置开发时的代理、Mock 等
- **生产环境配置**: 使用 `.env.production` 配置生产环境的接口地址、压缩选项等
- **通用配置**: 使用 `.env` 配置所有环境都需要的变量，如应用标题、端口号等

### 7. 注意事项

- 环境变量必须以 `VITE_` 开头才能在客户端代码中访问
- 修改环境变量后需要重启开发服务器才能生效
- `.env.local` 文件会被 git 忽略，适合存放敏感信息或本地特定配置
