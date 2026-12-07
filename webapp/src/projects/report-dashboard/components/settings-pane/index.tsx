import { computed, defineComponent, inject, ref, resolveComponent, provide } from "vue";
import { InfoFilled } from "@szkingdom.koca/icons-vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { cloneDeep, get, isNil, set } from "lodash-es";
import SetterMap from "../../setters";
import MaterialsMap from "../../materials";
import { materialKeyOf } from "../../utils";
import "./index.scss";

const SetterItem = defineComponent({
  props: {
    node: {
      type: Object,
      default: () => ({}),
    },
    model: {
      type: Object,
      default: () => ({}),
    },
    nodeId: {
      type: String,
      default: "",
    },
    filter: {
      type: Function,
      default: null,
    },
  },
  setup(props) {
    const { t } = useI18n();

    const val = computed({
      get() {
        const v = get(props.model, props.node.prop);
        if (props.node.ignoreProp) {
          return props.model;
        }
        if (isNil(v) && !isNil(props.node.defaultValue)) {
          set(props.model, props.node.prop, cloneDeep(props.node.defaultValue));
        }
        return get(props.model, props.node.prop);
      },
      set(v) {
        if (props.node.ignoreProp) {
          Object.assign(props.model, v);
          return;
        }
        if (!props.node.prop) return;
        set(props.model, props.node.prop, v);
      },
    });

    const render = ({
      label,
      setter,
      setterProps,
      width,
      tips = "",
      onShow = {},
      children = [],
    }) => {
      if (typeof setter === "string") {
        if (typeof onShow === "function" && !onShow(props.model)) {
          return null;
        }
        if (typeof props.filter === "function" && !props.filter({ setter })) {
          return null;
        }
        if (setter === "ObjectSetter") {
          return (
            <kui-collapse-item title={label} name={label}>
              {(children || []).map((item) => (
                <SetterItem
                  node={item}
                  model={props.model}
                  nodeId={props.nodeId}
                  filter={props.filter}
                />
              ))}
            </kui-collapse-item>
          );
        }
        const Comp: any = SetterMap[setter] || resolveComponent(setter);
        return (
          <div class="bi-setter-item">
            <div class="bi-setter-item__header">
              <span>{label}</span>
              {!!tips?.length && (
                <el-tooltip effect="dark" content={tips} raw-content placement="top">
                  <kui-icon style="cursor: pointer; margin-left: 4px;">
                    <InfoFilled />
                  </kui-icon>
                </el-tooltip>
              )}
            </div>
            <div class="bi-setter-item__content">
              <Comp
                {...setterProps}
                v-model={val.value}
                style={{ width: width ?? "100%" }}
                model={props.model}
                nodeId={props.nodeId}
              />
            </div>
          </div>
        );
      }
      return null;
    };

    return () => {
      return render(props.node);
    };
  },
});

export default defineComponent({
  name: "SettingsPane",
  props: {
    type: {
      type: String,
      default: "",
    },
    modelValue: {
      type: Object,
      default: () => ({}),
    },
    // 只有type=data需要传递，因为不同的componentType会存在不同的data配置
    componentType: {
      type: String,
      default: "",
    },
    nodeId: {
      type: String,
      default: "",
    },
    config: {
      type: Array as any,
      default: null,
    },
    isRoot: {
      type: Boolean,
      default: true,
    },
    filter: {
      type: Function,
      default: null,
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const settings = inject("settings") as any;
    const designerType = inject("designerType") as any;
    const isFixed = !!settings.value.isFixed;
    const { t } = useI18n();
    const ctx = {
      isFixed,
      componentType: props.componentType,
      nodeId: props.nodeId,
      designerType,
    };

    const config = computed<any[]>(() => {
      if (props.config?.length) {
        return props.config;
      }
      return (
        (MaterialsMap[materialKeyOf(props.type)]?.(t, ctx) || [])?.props || []
      ).filter(Boolean);
    });

    const model = ref(
      config.value
        .filter((i) => i.setter === "ObjectSetter" && i.setterProps?.collapse === false)
        .map((i) => i.label),
    );

    const val = computed({
      get() {
        return props.modelValue;
      },
      set(value) {
        emit("update:modelValue", value);
      },
    });

    if (props.isRoot) {
      provide(
        "rootModel",
        computed(() => props.modelValue),
      );
    }

    return () => {
      return (
        <div class="bi-settings-pane">
          {config.value.length ? (
            <kui-collapse v-model={model.value}>
              {config.value.map((item) => (
                <SetterItem
                  node={item}
                  model={val.value}
                  nodeId={props.nodeId}
                  filter={props.filter}
                />
              ))}
            </kui-collapse>
          ) : (
            <kui-empty
              image
              empty-text={t("reportDashboard.designerLayout.noProperties")}
              style="margin-top: 40px;"
            />
          )}
        </div>
      );
    };
  },
});
