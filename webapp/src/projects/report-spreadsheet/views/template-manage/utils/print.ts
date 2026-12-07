/**
 *
 * @param buffer pdf二进制流数据
 * @param {Object} options
 * @param {number} options.timeout 清理iframe的时间 默认30s
 */

export function printPDFBuffer(buffer, options?: any): void {
  const timeoutDuration = options?.timeout ?? 30000;

  const blob = new Blob([buffer], { type: "application/pdf" });
  const url = URL.createObjectURL(blob);

  const iframe = document.createElement("iframe");
  Object.assign(iframe.style, {
    position: "fixed",
    right: "0",
    bottom: "0",
    width: "0",
    height: "0",
    border: "none",
    visibility: "hidden",
  });
  iframe.src = url;

  let timeoutId: ReturnType<typeof setTimeout> | null = null;
  let hasCleaned = false;

  const cleanup = () => {
    if (hasCleaned) return;
    hasCleaned = true;

    if (timeoutId) clearTimeout(timeoutId);
    try {
      iframe.contentWindow?.removeEventListener("afterprint", onAfterPrint);
    } catch {}
    window.removeEventListener("focus", onWindowFocus);

    URL.revokeObjectURL(url);
    iframe.remove();
  };

  const onAfterPrint = () => {
    cleanup();
  };

  const onWindowFocus = () => {
    // 用户关闭打印窗口后，页面恢复焦点，这个时候可以清理 iframe
    // 设置一个短延迟确保打印窗口已完全关闭
    setTimeout(() => {
      cleanup();
    }, 300);
  };

  iframe.onload = () => {
    const contentWindow = iframe.contentWindow;
    if (!contentWindow) return;

    try {
      contentWindow.addEventListener("afterprint", onAfterPrint);
    } catch {}

    window.addEventListener("focus", onWindowFocus);

    timeoutId = setTimeout(() => {
      console.warn("打印未完成或未触发 afterprint，超时清理");
      cleanup();
    }, timeoutDuration);

    setTimeout(() => {
      contentWindow.focus();
      contentWindow.print();
    }, 100);
  };

  document.body.appendChild(iframe);
}