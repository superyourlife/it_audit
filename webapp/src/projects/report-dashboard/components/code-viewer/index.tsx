import { defineComponent, ref, onMounted, PropType } from "vue";
import { Copy, SuccessFilled } from "@szkingdom.koca/icons-vue";
import { codeToHtml } from "shiki";
import "./index.scss";

export default defineComponent({
  name: "CodeHighlighter",
  props: {
    code: {
      type: String,
      default: "",
    },
    lang: {
      type: String as PropType<string>,
      default: "tsx",
    },
    theme: {
      type: String as PropType<string>,
      default: "one-light",
    },
    height: {
      type: [Number, String],
      default: 200,
    },
  },
  setup(props) {
    const highlightedCode = ref("");
    const isCopied = ref(false);

    const copy = async () => {
      const text = props.code;
      try {
        if (navigator.clipboard && window.isSecureContext) {
          await navigator.clipboard.writeText(text);
        } else {
          // 创建textarea
          const textArea = document.createElement("textarea");
          textArea.value = text;
          // 使textarea不在viewport，同时设置不可见
          document.body.appendChild(textArea);
          textArea.focus();
          textArea.select();
          await new Promise<void>((res, rej) => {
            // 执行复制命令并移除文本框
            document.execCommand("copy") ? res() : rej();
            textArea.remove();
          });
        }

        // 复制成功后显示成功图标
        isCopied.value = true;

        // 2秒后还原图标
        setTimeout(() => {
          isCopied.value = false;
        }, 2000);
      } catch (error) {
        console.error("复制失败:", error);
      }
    };

    const wrapLineNum = (html) => {
      const lines = html.match(/<span class="line">(.+?)\n/g);
      // 不知道为啥第一行样式总是不对，只好新增一个空行，然后隐藏本行
      lines.unshift(`<span class="line"></span>\n`);
      const wrapLines = lines
        .map((line, index) => {
          return line.replace(
            `<span class="line">`,
            `<span class="line"><span class="line-number">${index}</span>`,
          );
        })
        .join("");
      highlightedCode.value = `
      <pre class="shiki with-line-numbers">
        <code>${wrapLines}</code>  
      </pre>
      `;
    };

    onMounted(async () => {
      highlightedCode.value = await codeToHtml(props.code, {
        lang: props.lang,
        theme: props.theme,
      });
      wrapLineNum(highlightedCode.value);
    });

    return () => (
      <div
        class="code-viewer"
        style={{ height: typeof props.height === "number" ? `${props.height}px` : props.height }}
      >
        <div class="code-viewer-wrapper">
          <div
            class="shiki"
            innerHTML={highlightedCode.value}
            style={{
              borderRadius: "6px",
              overflowX: "auto",
              fontSize: "0.9em",
              lineHeight: "1.5",
            }}
          />
        </div>
        <kui-icon class="copy-btn" onClick={copy}>
          <transition name="icon-fade" mode="out-in">
            {isCopied.value ? <SuccessFilled key="success" color="#6ec3ac" /> : <Copy key="copy" />}
          </transition>
        </kui-icon>
      </div>
    );
  },
});
