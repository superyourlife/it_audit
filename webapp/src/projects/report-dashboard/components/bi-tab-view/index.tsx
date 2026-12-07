import { defineComponent, ref, computed, watch } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { debounce } from "lodash-es";
import { useEvents } from "@/projects/report-dashboard/utils/useEvents";
import { useVarsStoreWithOut } from "@/projects/report-dashboard/store/varsStore";
import BiView from "../bi-view";
import "./index.scss";

export default defineComponent({
  name: "BiTabView",
  props: {
    isDesign: {
      type: Boolean,
      default: false,
    },
    config: {
      type: Object,
      default: () => ({}),
    },
    id: {
      type: String,
      default: "",
    },
  },
  setup(props, { emit }) {
    const { t } = useI18n();
    const varsStore = useVarsStoreWithOut();
    const curTab = ref<string>("");
    const key = ref(0);

    useEvents(props.id, {
      forceRender() {
        key.value++;
      },
    });

    const tabs = computed(() => {
      const _tabs = (props.config.tabs || []).filter((item) => {
        if (!item.config?.conditionExpression) return true;
        const str = item.config?.conditionExpression.replace(/#{(.+)}/g, (_, p1) => p1);
        try {
          const func = new Function(
            "ctx",
            `with (ctx || {}) { try { return ${str} } catch(e) { return false }  }`,
          );
          return func(varsStore.getAllVars);
        } catch (e) {
          return true;
        }
      });
      return _tabs;
    });

    const initCurTab = () => {
      const exist = tabs.value.find((i) => i.id === curTab.value);
      if (exist) return;
      if (!tabs.value.length) {
        curTab.value = "";
      } else {
        curTab.value = tabs.value[0].id;
      }
    };

    const debounceInitCurTab = debounce(initCurTab, 300);

    watch(() => tabs.value, debounceInitCurTab, { immediate: true, deep: true });

    return () => {
      if (tabs.value.length === 1 && props.config.flatWhenOnlyOne) {
        return (
          <BiView
            config={tabs.value[0].config}
            id={tabs.value[0].id}
            key={tabs.value[0].id}
            isDesign={props.isDesign}
            style="width: 100%;height: 100%;"
          />
        );
      }
      return (
        <div class="bi-tab-view">
          {tabs.value.length ? (
            <kui-tabs size="small" v-model={curTab.value} key={key.value}>
              {tabs.value.map((item) => {
                return (
                  <kui-tab-pane name={item.id} label={item.name} key={item.id}>
                    {item.config ? (
                      <BiView
                        config={item.config}
                        id={item.id}
                        isDesign={props.isDesign}
                        isNest={true}
                        style="width: 100%;height: 100%;"
                      />
                    ) : null}
                  </kui-tab-pane>
                );
              })}
            </kui-tabs>
          ) : (
            <kui-empty empty-text={t("reportDashboard.biTabView.noConfig")} />
          )}
        </div>
      );
    };
  },
});
