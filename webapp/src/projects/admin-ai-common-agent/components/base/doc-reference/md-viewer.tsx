import { defineComponent } from "vue";
import MarkdownIt from "markdown-it";
import mdItCustomAttrs from "markdown-it-custom-attrs";
import { Fancybox } from "@fancyapps/ui";
import "@fancyapps/ui/dist/fancybox/fancybox.css";

export default defineComponent({
  name: "MdViewer",
  props: ["config"],
  setup(props) {
    const renderText = ref("");
    const currentAnchor = ref("");
    const mdi = new MarkdownIt({
      html: true,
      linkify: true,
      breaks: true,
      typographer: true,
    });
    function highlightUnderHeadingPlugin(md: any) {
      let isUnderTargetHeading = false;

      // 添加一个新的渲染规则
      const defaultRender =
        md.renderer.rules.text ||
        function (tokens: any, idx: any) {
          return tokens[idx].content;
        };

      md.renderer.rules.text = function (tokens: any, idx: any) {
        if (tokens[idx].attrs) return `<mark>${tokens[idx].content}</mark>`;

        return defaultRender(tokens, idx);
      };

      md.core.ruler.push("track_headings", (state: any) => {
        props.config.title.forEach((item: any) => {
          let lastHeadingLevel = 0;
          let lastHeadingText = "";

          state.tokens.forEach((token: any, index: any) => {
            if (token.type === "heading_open") {
              lastHeadingLevel = parseInt(token.tag.slice(1));
              const nextToken = state.tokens[index + 1];
              lastHeadingText = nextToken && nextToken.type === "inline" ? nextToken.content : "";

              if (lastHeadingLevel === +item.level && lastHeadingText === item.content)
                isUnderTargetHeading = true;
              else isUnderTargetHeading = false;
            } else if (token.type === "inline") {
              if (isUnderTargetHeading) {
                token.children.forEach((child: any) => {
                  if (child.type === "text") child.attrPush(["class", "highlight-section"]);
                });
              }
            }
          });
        });
      });
    }

    mdi.use(highlightUnderHeadingPlugin);

    mdi.use(mdItCustomAttrs, "image", { "data-fancybox": "gallery" });

    watch(
      () => props.config,
      async (config) => {
        renderText.value = "";
        currentAnchor.value = "";
        if (config) {
          try {
            renderText.value = config.content;
          } catch (err) {}
        }
      },
      { deep: true, immediate: true },
    );

    onMounted(() => {
      Fancybox.bind('[data-fancybox="gallery"]', {
        Images: {
          zoom: false,
        },
      });
    });
    return () => {
      return (
        renderText.value && (
          <div
            id="MarkdownRenderContainer"
            class="markdown-content"
            v-html={mdi.render(renderText.value)}
          />
        )
      );
    };
  },
});
