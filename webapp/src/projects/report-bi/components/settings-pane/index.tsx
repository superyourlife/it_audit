import { defineComponent, computed, resolveComponent, ref } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { get, set, isNil } from "lodash-es";
import pivotConfig from "./pivot.config";
import adHocConfig from "./adhoc.config";
import FieldDropZone from "./components/fields-dropzone";
import FormDesign from "./components/form-design";
import ConditionRules from "./components/condition-rules";
import RedirectRules from "./components/redirect-rules";
import StyleSettings from "./components/style-settings";
import ParamsSelect from "./components/params-select";
import "./index.scss";

const materialsMap = {
  pivotTable: pivotConfig,
  adhoc: adHocConfig,
};

const ExtraSetterMap = {
  FieldDropZone,
  FormDesign,
  ConditionRules,
  RedirectRules,
  StyleSettings,
  ParamsSelect,
};

const SetterItem = defineComponent({
  props: {
    node: {
      type: Object,
      required: true,
    },
    model: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props) {
    const { t } = useI18n();

    const val = computed({
      get() {
        const v = get(props.model, props.node.prop);
        if (isNil(v) && !isNil(props.node.defaultValue)) {
          set(props.model, props.node.prop, props.node.defaultValue);
        }
        return get(props.model, props.node.prop);
      },
      set(v) {
        if (!props.node.prop) return;
        set(props.model, props.node.prop, v);
      },
    });

    const render = ({ label, setter, setterProps, onShow = {} }) => {
      if (typeof setter === "string") {
        const Comp: any = ExtraSetterMap[setter] || resolveComponent(setter);
        if (typeof onShow === "function" && !onShow(props.model)) {
          return null;
        }
        return (
          <div class="bi-setter-item">
            <div class="bi-setter-item__header">
              <span>{t(label)}</span>
            </div>
            <div class="bi-setter-item__content">
              <Comp {...setterProps} v-model={val.value} style="width: 100%;" />
            </div>
          </div>
        );
      }
      return null;
    };

    return () => {
      const node = props.node! as any;
      if (node.setter === "ObjectSetter") {
        return (
          <kui-collapse-item title={t(node.label)} name={t(node.label)}>
            {(node.children || []).map((item) => (
              <SetterItem node={item} model={props.model} />
            ))}
          </kui-collapse-item>
        );
      }
      return render(node);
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
    subType: {
      type: String,
      default: "props",
    },
    modelValue: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const result = materialsMap[props.type]?.(t);
    const config = result[props.subType] as any[];
    const model = ref(
      config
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

    return () => {
      return (
        <div class="bi-settings-pane">
          <kui-collapse v-model={model.value}>
            {config.map((item) => (
              <SetterItem node={item} model={val.value} />
            ))}
          </kui-collapse>
        </div>
      );
    };
  },
});
