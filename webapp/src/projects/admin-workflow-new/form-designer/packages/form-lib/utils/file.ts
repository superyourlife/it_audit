import { ElMessage } from "element-plus";

export const isFileSizeCompliant = (size, { maxSize, minSize }) => {
  size = size / 1024 / 1024; // B =》 MB
  if (maxSize && size > maxSize) {
    ElMessage.warning(`文件大小不能超过${maxSize}MB`);
    return false;
  }
  if (minSize && size < minSize) {
    ElMessage.warning(`文件大小不能小于${minSize}MB`);
    return false;
  }
  return true;
};

export function downloadByUrl({
  url,
  target = "_blank",
  fileName,
}: {
  url: string;
  target?: TargetContext;
  fileName?: string;
}): boolean {
  const isChrome = window.navigator.userAgent.toLowerCase().indexOf("chrome") > -1;
  const isSafari = window.navigator.userAgent.toLowerCase().indexOf("safari") > -1;

  if (/(iP)/g.test(window.navigator.userAgent)) {
    console.error("Your browser does not support download!");
    return false;
  }
  if (isChrome || isSafari) {
    const link = document.createElement("a");
    link.href = url;
    link.target = target;

    if (link.download !== undefined) {
      link.download = fileName || url.substring(url.lastIndexOf("/") + 1, url.length);
    }

    if (document.createEvent) {
      const e = document.createEvent("MouseEvents");
      e.initEvent("click", true, true);
      link.dispatchEvent(e);
      return true;
    }
  }
  if (url.indexOf("?") === -1) {
    url += "?download";
  }

  openWindow(url, { target });
  return true;
}

export function openWindow(
  url: string,
  opt?: {
    target?: TargetContext | string;
    noopener?: boolean;
    noreferrer?: boolean;
    alwaysRaised?: boolean;
  },
) {
  const { target = "__blank", noopener = true, noreferrer = true, alwaysRaised } = opt || {};
  const feature: string[] = [];

  noopener && feature.push("noopener=yes");
  noreferrer && feature.push("noreferrer=yes");
  alwaysRaised && feature.push("alwaysRaised=yes");

  window.open(url, target, feature.join(","));
}
