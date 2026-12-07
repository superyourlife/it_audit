import { useRedirect } from "@/projects/report-base/redirect";
import { useRouter } from "vue-router";

export function useAnchorRedirect(config, isDesign = false) {
  // TODO vue-router跳转
  const router = useRouter();
  const { createRedirectUrl, processParams } = useRedirect();

  const hasRedirectAnchor = (anchorId) => {
    return (config.redirects || []).some((i: any) => i.value === anchorId);
  };

  const handleRedirect = (anchorId, target = {}) => {
    const redirectConfig = (config.redirects || []).find((i: any) => i.value === anchorId);
    if (!redirectConfig || !redirectConfig.targetUrl) {
      return;
    }
    console.debug("当前跳转数据", target);
    let url: any = "";
    if (redirectConfig.type === "internal") {
      const [type, id] = redirectConfig.targetUrl.split("_");
      url = createRedirectUrl(id, type, { custom: true });
    } else {
      url = redirectConfig.targetUrl;
    }
    url = processParams(url, redirectConfig.params, target);

    // 运行时在iframe中，渲染态打开新tab，避免对当前设计状态有影响
    if (window.parent !== window) {
      return window.parent.postMessage({
        type: "redirect-url",
        data: url,
      });
    }
    // 如果在设计状态，默认新标签打开
    const _target = isDesign ? "_blank" : redirectConfig.openType;
    if (redirectConfig.type === "internal") {
      window.open(`/#${url}`, _target);
    } else {
      window.open(url, _target);
    }
  };

  return {
    hasRedirectAnchor,
    handleRedirect,
  };
}
