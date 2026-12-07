import { defineComponent, inject, ref } from "vue";
import Workbench from "/@/projects/report-base/form-designer/index";
import { defaultPageMeta } from "/@/projects/report-base/form-designer/extend";

export default defineComponent({
  name: "FormDesigner",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const options = inject<Ref<any>>("fieldOptionsList", ref<any[]>([]))!;
    const saveMeta = inject<Function>("saveMeta");
    const val = computed({
      get() {
        return props.modelValue;
      },
      set(v) {
        emit("update:modelValue", v);
      },
    });
    const extendApi = (_emit) => {
      return {
        queryPageMeta() {
          return new Promise((resolve) => {
            const schema = JSON.parse(props.modelValue || "{}");
            if (schema.componentName === "kui-b-page") {
              resolve({ data: { pageMeta: schema } });
            } else {
              const schema: any = JSON.parse(JSON.stringify(defaultPageMeta));
              schema.children[0].props.size = "small";
              resolve({ data: { pageMeta: schema } });
            }
          });
        },
        savePageMeta(_id, meta) {
          return new Promise((resolve) => {
            meta.__formMeta = meta.children[0].children.reduce((m, item) => {
              m[item.props.prop] = {
                type: options.value.find((i) => i.value === item.props.prop)?.type,
                // 如果包含multiple，说明是多选下拉，操作符为IN
                // 如果isRange: true或者type: dateRange，说明是时间范围，操作符为BETWEEN
                // 其余的，都是equal
                operator: item.props.multiple
                  ? "IN"
                  : item.props.isRange ||
                      (item.props.type || "").toLowerCase().indexOf("range") > -1
                    ? "BETWEEN"
                    : "EQUAL",
              };
              return m;
            }, {});
            _emit("update:modelValue", JSON.stringify(meta));
            saveMeta?.();
            resolve({});
          });
        },
      };
    };

    return () => {
      return <Workbench extendApi={extendApi} v-model={val.value} />;
    };
  },
});
