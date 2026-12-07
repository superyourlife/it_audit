import { defineComponent, ref, computed } from "vue";
import { InfoFilled } from "@szkingdom.koca/icons-vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { useEvents } from "@/projects/report-dashboard/utils/useEvents";
import { useVarsStoreWithOut } from "@/projects/report-dashboard/store/varsStore";
import { replaceStr } from "@/projects/report-dashboard/utils/tool";
import BiView from "../bi-view";
import LinkText from "../link-text";
import "./index.scss";

export default defineComponent({
  name: "BiCombineView",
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
    const key = ref(0);

    useEvents(props.id, {
      forceRender() {
        key.value++;
      },
    });

    const views = computed(() => {
      const _views = (props.config.tabs || []).filter((item) => {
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
      return _views;
    });

    return () => {
      const showHeader = !!(props.config.title || props.config.subTitle);

      return (
        <div class={["bi-combine-view", showHeader && "with-header"]} key={key.value}>
          {showHeader && (
            <div class="bi-combine-view__header">
              <span class="title">
                <LinkText config={props.config} isDesign={props.isDesign} id="title">
                  {replaceStr(props.config.title, varsStore.getAllVars)}
                </LinkText>
                {!!props.config.subTitle?.length && (
                  <kui-tooltip
                    effect="dark"
                    content={replaceStr(props.config.subTitle, varsStore.getAllVars)}
                    placement="top"
                  >
                    <kui-icon style="margin: 0 6px; font-size: 12px;">
                      <InfoFilled />
                    </kui-icon>
                  </kui-tooltip>
                )}
              </span>
            </div>
          )}
          <div class="bi-combine-view__container">
            {!views.value.length ? (
              <kui-empty
                empty-text={t("reportDashboard.biCombineView.noConfig")}
                style="width: 100%"
              />
            ) : (
              views.value.map((item) => {
                return (
                  <div class="bi-combine-view__item" key={item.id}>
                    {item.config ? (
                      <BiView
                        config={item.config}
                        id={item.id}
                        isDesign={props.isDesign}
                        isNest={true}
                        style="width: 100%;height: 100%;"
                      />
                    ) : null}
                  </div>
                );
              })
            )}
          </div>
        </div>
      );
    };
  },
});
