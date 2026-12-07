/*
 * @Author: luoguo
 * @Date: 2025-06-18 14:00:25
 * @LastEditTime: 2025-06-18 14:07:03
 * @LastEditors: luoguo
 * @Description:
 */
export function isMobileFlow() {
  return location.pathname.endsWith("/mobile.html");
}
