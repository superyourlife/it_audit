import { defineComponent, provide } from "vue";
import SettingPanel from "./setting-panel";
import Sheet from "./sheet/layout";
import { DArrowLeft, DArrowRight } from "@szkingdom.koca/icons-vue";
import { useProvideUniverAPI } from "../../hooks/use-univer";
import "./index.scss";
import { useRoute } from "vue-router";
import { ElMessage } from "element-plus";

import { provideExpression } from "./components/expression/expression";
import Expression from "./components/expression";
import { useUnload } from "../../hooks/useUnload";

export default defineComponent({
  name: "Designer",
  setup() {
    const isCollapse = ref(false);

    const { query } = useRoute();

    if (!query.reportId) {
      ElMessage.error("请传入报表唯一标识[reportId]！");
    }
    provide("reportId", query.reportId);
    provide("reportName", query.reportName);
    provideExpression();

    const toggleCollapse = () => {
      isCollapse.value = !isCollapse.value;
    };

    const { univerAPIRef } = useProvideUniverAPI();
    useUnload(univerAPIRef);

    return () => (
      <div class="designer-layout">
        <section class={["main-part", isCollapse.value ? "is-collapse" : ""]}>
          <Sheet />
        </section>
        <section class={["right-part", isCollapse.value ? "is-collapse" : ""]}>
          <SettingPanel>
            {{
              barIcon() {
                return (
                  <kui-icon class="collapse-btn" size={12} onClick={toggleCollapse}>
                    {isCollapse.value ? <DArrowLeft /> : <DArrowRight />}
                  </kui-icon>
                );
              },
            }}
          </SettingPanel>
        </section>
        <Expression />
      </div>
    );
  },
});
