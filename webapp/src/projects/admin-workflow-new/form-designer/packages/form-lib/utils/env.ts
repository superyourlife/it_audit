// export const

export const isMobile = (() => {
  // 这些是常见的移动浏览器用户代理字符串的一部分
  const mobileAgents = [
    "Android",
    "BlackBerry",
    "IEMobile",
    "iPad",
    "iPhone",
    "iPod",
    "Opera Mini",
    "Opera Mobi",
    "webOS",
  ];
  // 获取用户代理字符串
  const userAgent = navigator.userAgent;
  // 检查用户代理字符串是否包含移动浏览器的关键字
  for (let i = 0; i < mobileAgents.length; i++) {
    if (userAgent.indexOf(mobileAgents[i]) > -1) {
      return true; // 是移动端
    }
  }

  if (screen.width <= 600) {
    return true; // 是移动端
  }

  return false; // 不是移动端，可能是PC端
})();
