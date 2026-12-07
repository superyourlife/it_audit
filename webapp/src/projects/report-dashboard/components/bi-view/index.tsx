import { defineComponent, ref, computed, inject } from "vue";
import { MoreFilled, Filter, InfoFilled } from "@szkingdom.koca/icons-vue";
import { useElementSize } from "@vueuse/core";
import { useCompConfig } from "@/projects/report-dashboard/utils/components";
import { getOperatorOptions } from "@/projects/report-dashboard/utils/const";
import { extendCompMap } from "/@/projects/report-dashboard/extend/components";
import { replaceStr } from "@/projects/report-dashboard/utils/tool";
import { useVarsStoreWithOut } from "@/projects/report-dashboard/store/varsStore";
import LinkText from "../link-text";
import "./index.scss";
import { useI18n } from "@szkingdom.koca/template/hooks";

const CompMap = {
  ...extendCompMap,
};

export default defineComponent({
  name: "BiView",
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
    isNest: {
      type: Boolean,
      default: false,
    },
    selfVars: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["operate"],
  setup(props, { emit, slots, expose }) {
    const { t } = useI18n();
    const settings = inject("settings") as any;
    const varsStore = useVarsStoreWithOut();
    const isFixed = !!settings.value.isFixed;
    const loading = ref(false);
    const setupState = ref(true);
    const containerRef = ref();
    const compRef = ref();
    const { width, height } = useElementSize(containerRef);
    const params = ref<any[]>([]);
    const compType = computed(() => props.config?.componentType);
    const { compConfig } = useCompConfig(compType);
    const operatorOptions = getOperatorOptions(t);

    const isChart = computed(() => {
      return !["BiForm"].includes(props.config.componentType);
    });

    const dropdownItems = computed(() => {
      return [
        isChart.value && {
          label: t("reportDashboard.designerLayout.refresh"),
          value: "refresh",
        },
        props.isDesign && {
          label: t("reportDashboard.designerLayout.copy"),
          value: "copy",
        },
        props.isDesign && {
          label: t("reportDashboard.designerLayout.paste"),
          value: "paste",
        },
        props.isDesign && {
          label: t("reportDashboard.designerLayout.exportCode"),
          value: "generateCode",
        },
        props.isDesign && {
          label: t("reportDashboard.designerLayout.delete"),
          value: "delete",
        },
      ].filter(Boolean);
    });

    const handleCommand = (cmd) => {
      if (cmd === "refresh") {
        compRef.value?.makeRequest();
        return;
      }
      emit("operate", { id: props.id, type: cmd });
    };

    const handleSetParams = (p) => {
      params.value = p.map((i) => ({
        ...i,
        operator: operatorOptions.find((j) => j.value === (i.operator || "equal"))?.label,
      }));
    };

    expose(
      new Proxy(
        {},
        {
          get(_target, key) {
            return compRef.value?.[key];
          },
          has(_target, key) {
            return key in compRef.value;
          },
        },
      ),
    );

    return () => {
      const Comp = CompMap[props.config.componentType] || CompMap.BiChart;
      const hideHeader = props.isNest || !!isFixed || !!props.config.biView?.hideHeader;
      const hidePadding = props.isNest || !!isFixed || !!props.config.biView?.hidePadding;
      const renderHeight = hideHeader ? height.value : height.value - 24;

      return (
        <div
          class={["bi-view-wrapper", hideHeader && "hide-header", hidePadding && "hide-padding"]}
          ref={containerRef}
          v-loading={loading.value}
        >
          {!hideHeader && (
            <div class="bi-view-wrapper-header">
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
                {!!(isChart.value && params.value.length) && (
                  <kui-popover
                    title={t("reportDashboard.biView.conditionsAppliedToChart")}
                    width={240}
                    popper-class="bi-params-popover"
                  >
                    {{
                      reference() {
                        return (
                          <kui-icon class="bi-view-filter">
                            <Filter />
                          </kui-icon>
                        );
                      },
                      default() {
                        return (
                          <div class="bi-params-list">
                            {params.value.map((i) => {
                              return (
                                <div class="bi-params-list-item">
                                  <span class="label" title={i.label + i.operator}>
                                    {i.label}
                                    {i.operator}：
                                  </span>
                                  <span class="value" title={i.value}>
                                    {i.value}
                                  </span>
                                </div>
                              );
                            })}
                          </div>
                        );
                      },
                    }}
                  </kui-popover>
                )}
              </span>
              <kui-dropdown items={dropdownItems.value} size="small" onCommand={handleCommand}>
                <kui-icon class="bi-more">
                  <MoreFilled />
                </kui-icon>
              </kui-dropdown>
            </div>
          )}
          <Comp
            class="bi-view"
            ref={compRef}
            id={props.id}
            isDesign={props.isDesign}
            config={props.config}
            width={width.value}
            height={renderHeight}
            selfVars={props.selfVars}
            onSetParams={handleSetParams}
            v-model:loading={loading.value}
            v-model:setupState={setupState.value}
            v-slots={slots}
            style={{
              visibility: !compConfig.value?.hideEmpty && !setupState.value ? "hidden" : "visible",
            }}
          />
          {props.isDesign && !compConfig.value?.hideEmpty && !setupState.value && (
            <div
              class="bi-view-empty"
              style={{
                width: `${width.value}px`,
                height: `${renderHeight}px`,
                userSelect: "none",
              }}
            >
              <kui-empty image empty-text={t("reportDashboard.biView.emptyTip")} />
            </div>
          )}
        </div>
      );
    };
  },
});
