---
name: micro-frontend-message-protocol
description: KOCA TEMPLATE 微前端消息通讯协议，包括消息体结构、发送和接收消息列表、以及关键消息的数据结构
---

## 消息体结构

| 协议参数 | 参数说明 | 格式 |
| --- | --- | --- |
| topic | 消息名/主题 | string |
| uid | 消息唯一标识 | string |
| from | 消息来源 | string |
| body | 消息体 | object |

## 通用消息机制

### 发送消息

```javascript
const msg = {
  topic: "XXX",
  uid: "",
  from: "koca",
  body: null,
};
window.parent.postMessage(msg, "*");
```

### 接收消息

```javascript
window.addEventListener("message", (event) => {
  const { topic, body, uid, from } = event.data;
  const targetIframe = event.source;
  if (topic === "XXX") {
    // 处理逻辑
  }
});
```

## 发送消息名列表

| 发送消息名 | 消息说明 |
| --- | --- |
| appMounted | 子系统初始化之后会发送给顶层框架的消息 |
| sessionExpiration | 子系统会话过期时会发送给顶层框架的消息 |
| routerPush | 子系统路由跳转时发送给顶层框架的消息 |
| closeMainTab | 子系统需要主系统页签时会发送给顶层框架的消息 |
| showMessage | 子系统消息提示时会发送给顶层框架的消息 |
| versionChange | 子系统版本更新时会发送给顶层框架的消息 |
| sysRootFontSize | 子系统跟节点字体大小更新时会发送给顶层框架的消息 |
| sysConfig | 子系统需要同步配置时会发送给顶层框架的消息 |

## 接收消息名列表

| 接收消息名 | 消息说明 |
| --- | --- |
| appMounted | 接收顶层框架的消息，顶层框架接收到顶层框架初始化消息之后需要发送相同消息名的消息到子系统 |
| refreshPage | 接收顶层框架的消息，需要子系统刷新页面时，顶层框架可以发送此消息 |
| routeChange | 接收顶层框架的消息，需要子系统路由跳转时，顶层框架可以发送此消息 |
| sysCachedTabList | 接收顶层框架的消息，需要子系统同步缓存页签列表时，顶层框架可以发送此消息 |
| sysRootFontSize | 接收顶层框架的消息，需要子系统同步字体大小时，顶层框架可以发送此消息 |
| sysConfig | 接收顶层框架的消息，需要子系统修改项目时，顶层框架可以发送此消息 |

## 关键消息数据结构

### 发送 appMounted 消息

子系统初始化完毕后，向主系统发送 `appMounted` 消息，通知主系统传递认证信息：

```javascript
const location = {
  hash: window.location.hash,
  host: window.location.host,
  href: window.location.href,
  origin: window.location.origin,
};
const msg = {
  topic: "appMounted",
  uid: "",
  from: "koca",
  body: {
    location
  }
};
window.parent.postMessage(msg, "*");
```

### 发送 sessionExpiration 消息

```javascript
{
  topic: 'sessionExpiration',
  uid: uid,
  from: 'koca',
  body: {}
}
```

### 接收 appMounted 消息数据结构

主系统在接收到子系统发送的 `appMounted` 消息时，需要同样发送一个名为 `appMounted` 的消息给到子系统。

**消息体结构**：

| 属性名 | 属性说明 | 是否必传 |
| --- | --- | --- |
| userInfo | 认证信息 | 是 |
| cachedTabList | 页签缓存数据 | - |
| menuArr | 菜单/按钮权限数据 | - |
| dict | 字典数据 | - |
| rootFontSize | 字体大小 | - |

**用户认证信息结构**：

```typescript
export interface UserInfo {
  loginType: string;
  loginName: string;
  userNo: string;
  userCode: string;
  userName: string;
  others: object;
  token?: string;
  [key: string]: any;
}
```

**示例数据**：

```javascript
// 用户认证信息
const userInfo = {
  "expireTime": 3600,
  "loginName": "8888",
  "userNo": "8888",
  "userName": "系统管理员",
  "userCode": "admin",
  "others": {
    "pwdExpiredFlag": "1",
    "sysDate": "2025-02-10",
    "netno": "00",
    "isFirstLogin": "0",
    "loginName": "admin",
    "pwdExpireRemind": "-1",
    "tenantid": null,
    "gStationAddr": "",
    "orgid": "00"
  },
  "token": "b4du0XkUgNktAGl71isgv"
};

// 页签缓存数据（路由的 fullpath 数组）
const cachedTabList = [
  "/home?keepAlive=2",
  "/omc/renderer/index?code=common_qry-basic-tradeMarket"
];

// 菜单/按钮权限数据
const menuArr = [
  {
    "sysId": "1",
    "menuId": "891000000",
    "menuStatus": "0",
    "menuType": "0",
    "menuName": "基础数据",
    "menuUrl": "",
    "parentMenu": "0",
    "children": []
  }
];

// 字典数据
const dict = {
  20000: [
    {
      "dictCode": "20000",
      "dictItem": "1",
      "dictItemName": "是",
      "dictOrd": 1
    }
  ]
};

// 字体大小
const rootFontSize = 12;

// 主系统发送消息
const msg = {
  topic: "appMounted",
  uid: uid,
  from: "主系统",
  body: {
    userInfo,
    cachedTabList,
    menuArr,
    dict,
    rootFontSize,
  }
};
targetIframe.postMessage(msg, "*");
```

**主系统接收消息示例**：

```javascript
window.addEventListener("message", (event) => {
  const { topic, body, uid, from } = event.data;
  const targetIframe = event.source;
  if (topic === "appMounted") {
    const msg = {
      topic: "appMounted",
      uid: uid,
      from: "主系统",
      body: {
        userInfo,
        cachedTabList,
        menuArr,
        dict,
        rootFontSize,
      }
    };
    targetIframe.postMessage(msg, "*");
  }
});
```

**子系统接收消息示例**：

```javascript
window.addEventListener("message", (event) => {
  const { topic, body, uid, from } = event.data;
  if (topic === "appMounted") {
    const appMountedResponse = body || data;
    if (appMountedResponse.userInfo) {
      const userInfo = appMountedResponse.userInfo;
      const token = userInfo.token;
      if (token) {
        userStore.setToken(token);
        setSessionStorage("token", token, false);
        setLocalStorage("token", token, false);
      }
      userStore.setUserInfo(userInfo);
      handleCallback();
    }
    return;
  }
});
```
