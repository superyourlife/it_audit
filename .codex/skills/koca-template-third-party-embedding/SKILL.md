---
name: koca-template-third-party-embedding
description: MUST be used for KOCA TEMPLATE Vue3 third-party platform embedding tasks. Covers iframe embedding, BroadcastChannel token communication, token expiration handling, and fullscreen configuration. ALWAYS use JWT_TOKEN_ENABLE for token authentication when embedding, configure BroadcastChannel channel name with the third-party platform, and use fullContent or headerSetting.show for hiding system framework elements.
license: MIT
metadata:
  author: koca
  version: "1.0.0"
---

KOCA TEMPLATE 嵌入第三方平台的最佳实践、iframe 嵌套方式、BroadcastChannel 通信、token 管理和全屏配置方法。

### iframe 嵌套方式
- 如何将 KOCA TEMPLATE 页面通过 iframe 形式嵌入到第三方平台？需要哪些配置步骤？ → See [koca-third-party-embedding-iframe](references/koca-third-party-embedding-iframe.md)
- 嵌入第三方平台时如何启用 JWT token 认证？如何配置 JWT_TOKEN_ENABLE？ → See [koca-third-party-embedding-iframe](references/koca-third-party-embedding-iframe.md)

### BroadcastChannel Token 通信
- 如何使用 BroadcastChannel API 从父窗口获取 token？如何设置通道监听？ → See [koca-third-party-embedding-token-broadcast](references/koca-third-party-embedding-token-broadcast.md)
- BroadcastChannel 的通道名如何与第三方平台协商？消息格式如何约定？ → See [koca-third-party-embedding-token-broadcast](references/koca-third-party-embedding-token-broadcast.md)
- BroadcastChannel 的浏览器兼容性如何？不支持时如何替代？ → See [koca-third-party-embedding-token-broadcast](references/koca-third-party-embedding-token-broadcast.md)

### Token 过期处理
- 当 token 过期时如何通知父窗口重新登录？如何在请求适配器中处理？ → See [koca-third-party-embedding-token-expiration](references/koca-third-party-embedding-token-expiration.md)
- 如何通过 BroadcastChannel 发送 token 过期事件？父窗口如何监听？ → See [koca-third-party-embedding-token-expiration](references/koca-third-party-embedding-token-expiration.md)
- token 过期处理的状态码如何定义？如何避免重复通知？ → See [koca-third-party-embedding-token-expiration](references/koca-third-party-embedding-token-expiration.md)

### 全屏配置
- 如何配置页面全屏显示以隐藏系统框架元素？fullContent 和 headerSetting.show 有什么区别？ → See [koca-third-party-embedding-fullscreen](references/koca-third-party-embedding-fullscreen.md)
- 如何配置单个页面全屏？如何通过路由 meta 或菜单链接配置？ → See [koca-third-party-embedding-fullscreen](references/koca-third-party-embedding-fullscreen.md)
- 全屏配置的优先级是什么？全局配置和路由配置如何选择？ → See [koca-third-party-embedding-fullscreen](references/koca-third-party-embedding-fullscreen.md)
