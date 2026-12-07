/**
 * @ Author: Jing Xu
 * @ Create Time: 2024-09-25 10:44:41
 * @ Description:
 */

import { defineComponent, onMounted } from "vue";
import { useRouter } from "vue-router";
import LowcodeRenderer from "@szkingdom.koca/lowcode-engine/web-renderer";
import "@szkingdom.koca/lowcode-engine/web-renderer/style.css";
import { getComponents } from "../../lowcode/utils/components";

const Renderer = defineComponent({
  props: ["schema", "registerRef", "special"],
  setup(props, { attrs }) {
    const router = useRouter();
    const { proxy } = getCurrentInstance()!;
    const globalContent = {
      api: {},
      $http: proxy?.$http,
      router,
    };
    const components = getComponents()

    onMounted(async () => {
      console.log(`1------page-onMounted`);
    });

    return () => {
      return (
        props.schema && (
          <div class={["lcp-common-page-box", props.special && "lc-c-special"]}>
            <LowcodeRenderer
              registerRef={(ctx) => props.registerRef?.(ctx)}
              schema={props.schema}
              global-content={globalContent}
              components={components}
              {...attrs}
            />
          </div>
        )
      );
    };
  },
});

const RendererHoc = (schema) => {
  return () => <Renderer schema={schema} />;
};

// const RendererHoc = (schema) => {
//   return defineComponent({
//     setup() {
//       return () => <Renderer schema={schema} />;
//     },
//   });
// };

export default Renderer;

export { RendererHoc };
