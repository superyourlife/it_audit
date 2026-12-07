import { defineComponent, ref } from "vue";
import TabProperty from "./tab-property";
import TabExpand from "./tab-expand";
import TabStyle from "./tab-style";
import TabAdvanced from "./tab-advanced";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "RangePanel",
  setup() {
    const activeTab = ref("");
    const { t } = useI18n();
    const panes = [
      {
        name: "property",
        label: t("attr.property.label"),
      },
      {
        name: "expand",
        label: t("attr.expand.label"),
      },
      {
        name: "style",
        label: t("attr.style.label"),
      },
      {
        name: "advanced",
        label: t("attr.advance.label"),
      },
    ];
    const expandRef = ref();
    const handleTabClick = (pane) => {
      if (pane.index == 1) {
        expandRef.value.init();
      }
    };

    return () => {
      return (
        <div class="range-panel" style="height: 100%">
          <kui-tabs
            v-model={activeTab.value}
            type="border-card"
            panes={panes}
            size="small"
            style="height: 100%"
            onTabClick={handleTabClick}
          >
            {{
              property() {
                return <TabProperty />;
              },
              expand() {
                return <TabExpand ref={expandRef} />;
              },
              style() {
                return <TabStyle />;
              },
              advanced() {
                return <TabAdvanced />;
              },
            }}
          </kui-tabs>
        </div>
      );
    };
  },
});
