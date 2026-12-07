import { defineComponent, ref, type PropType, getCurrentInstance, onMounted } from "vue";
import type { Node } from "@szkingdom.koca/lowcode-engine";

const moduleName = (window as any).__PRODUCTION__KOCA__CONF__?.MODULE_API_PREFIX
  ?.REPORT_BI_URL_PREFIX || "";

export default defineComponent({
  name: "SubjectSetter",
  emits: ["update:modelValue"],
  props: {
    modelValue: {
      type: String,
      required: true,
    },
    lcNode: {
      type: Object as PropType<Node>,
      required: true,
    },
  },
  setup(props, { emit }) {
    const { $http } = getCurrentInstance()?.proxy!;
    const reportSubjectTreeData = inject<any>("reportSubjectTreeData")!;
    const visible = ref(false);
    const model = ref<any>({ ...((props.modelValue as any) || {}) });
    const fieldsList = ref<any>([]);

    const fetchFields = async (id) => {
      model.value.labelField = "";
      model.value.valueField = "";
      fetchList(id);
    };

    const fetchList = async (id) => {
      if (!id) return;
      const { data } = await $http.post(moduleName + "report/subject/previewById", { id, rows: 1 });
      fieldsList.value = data.fields.map((i) => ({
        value: i.id,
        label: i.fieldName,
      }));
    };

    const handleSubmit = () => {
      emit("update:modelValue", { ...model.value });
      visible.value = false;
    };

    onMounted(() => {
      fetchList(model.value.id);
    });

    return () => {
      return (
        <>
          <kui-button size="small" onClick={() => (visible.value = true)}>
            从数据主题配置选项
          </kui-button>
          <kui-dialog
            v-model={visible.value}
            title="数据主题配置"
            ok-callback={handleSubmit}
            append-to-body
          >
            <kui-form inline={false}>
              <kui-form-item label="数据主题">
                <kui-tree-select
                  data={reportSubjectTreeData.value}
                  v-model={model.value.id}
                  onChange={fetchFields}
                  clearable
                  filterable={true}
                />
              </kui-form-item>
              <kui-form-item label="label字段">
                <kui-select options={fieldsList.value} v-model={model.value.labelField} clearable />
              </kui-form-item>
              <kui-form-item label="value字段">
                <kui-select options={fieldsList.value} v-model={model.value.valueField} clearable />
              </kui-form-item>
            </kui-form>
          </kui-dialog>
        </>
      );
    };
  },
});
