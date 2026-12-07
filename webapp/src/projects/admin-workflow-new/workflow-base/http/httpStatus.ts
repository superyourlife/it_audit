export const STATUS_MSG = {
  401: {
    "zh-CN": "会话过期！",
    en: "Session expired!",
  },
  403: {
    "zh-CN": "无权限！",
    en: "No permission!",
  },
  429: {
    "zh-CN": "访问次数过于频繁，请稍候再试！",
    en: "Access times are too frequent, please try again later!",
  },
  unknown: {
    "zh-CN": "未知错误！",
    en: "Unknown error!",
  },
};

export const STATUS_ALIAS = {
  SESSION_EXPIRATION: 401,
  NO_AUTHORITY: 403,
  FREQUENT_VISITS: 429,
};

export const CODE_MSG = {
  // auth/login
  "100036": "验证码校验不通过",
  "100053": "登录太频繁, 需要验证码验证",
  // auth/code.jpg
  "110008": "限流未设置规则",
  "110009": "访问频繁，请稍候再试",
};

export const CODE_ALIAS = {
  AUTH_CODE_REQUIRED: "100421",
  AUTH_CODE_ERROR: "100416",
  AUTH_CODE_RULE: "110008",
  AUTH_CODE_FREQUENT: "110009",
  AUTH_CODE_EXPIRE: "100424", // 图形验证码过期
  AUTH_CODE_SSO_EXPIRE: "100405",
};

export const THROW_MSG = {
  MULTIPLE_USER_LOGIN: {
    "zh-CN": "本地登录多个账号，当前登录用户状态失效!",
    en: "More than one user logined, session expired!",
  },
};
