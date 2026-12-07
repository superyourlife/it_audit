import { defineComponent, onMounted, onBeforeMount, ref } from "vue";
import { useRoute, useRouter } from "vue-router";

export default defineComponent({
  name: "Renderer",
  setup() {
    const { query } = useRoute();
    const router = useRouter();
    const iframeRef = ref<HTMLIFrameElement | null>(null);
    // 声明observer变量，以便在组件卸载时可以访问
    let observer: MutationObserver | null = null;

    // 获取当前文档的所有CSS变量
    const getCssVariables = () => {
      const styles = getComputedStyle(document.documentElement);
      const cssVarsKeys = Object.values(document.documentElement.style).filter(Boolean);
      const cssVars: Record<string, string> = {};

      for (let i = 0; i < cssVarsKeys.length; i++) {
        const prop = cssVarsKeys[i];
        if (prop.startsWith("--")) {
          cssVars[prop] = styles.getPropertyValue(prop);
        }
      }

      return cssVars;
    };

    // 将CSS变量传递给iframe
    const sendCssVariablesToIframe = () => {
      if (iframeRef.value && iframeRef.value.contentWindow) {
        const cssVars = getCssVariables();
        iframeRef.value.contentWindow.postMessage(
          {
            type: "css-variables",
            data: cssVars,
          },
          "*",
        );
      }
    };

    const redirect = ({ data }) => {
      if (data.type === "redirect-url") {
        router.push(data.data);
      }
    };

    onMounted(() => {
      window.addEventListener("message", redirect);

      // 监听iframe加载完成事件
      if (iframeRef.value) {
        iframeRef.value.addEventListener("load", sendCssVariablesToIframe);
      }

      // 监听CSS变量变化（如主题切换）
      observer = new MutationObserver(() => {
        sendCssVariablesToIframe();
      });

      observer.observe(document.documentElement, {
        attributes: true,
        attributeFilter: ["style", "class", "data-theme"],
      });
    });

    onBeforeMount(() => {
      window.removeEventListener("message", redirect);

      // 移除iframe的load事件监听器
      if (iframeRef.value) {
        iframeRef.value.removeEventListener("load", sendCssVariablesToIframe);
      }

      // 断开MutationObserver连接
      if (observer) {
        observer.disconnect();
        observer = null;
      }
    });

    return () => {
      const q = new URLSearchParams();
      Object.keys(query).forEach((key) => {
        q.append(key, query[key] as string);
      });
      return (
        <div style="height: 100%;margin:16px;background:#ffffff;">
          <iframe
            ref={iframeRef}
            src={`/bi.html?${q.toString()}`}
            frameborder="0"
            width="100%"
            height="100%"
          ></iframe>
        </div>
      );
    };
  },
});
