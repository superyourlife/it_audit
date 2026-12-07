import { defineComponent, inject, computed, ref } from "vue";
import { Plus, Edit, Delete } from "@szkingdom.koca/icons-vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { useOperator } from "/@/projects/report-bi/utils";
import "./index.scss";

export default defineComponent({
  name: "ConditionRules",
  props: {
    modelValue: {
      type: Array,
      default: () => [],
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const reportState = inject<any>("reportState")!;
    const options = inject<Ref<any>>("fieldOptionsList", ref<any[]>([]))!;
    const tempModel = ref<any>({});
    const dialogVisible = ref(false);
    const operator = useOperator(t);
    const items = computed(() => {
      return [
        {
          label: t("reportBi.settingsPane.conditionRules.operator"),
          prop: "op",
          mold: "select",
          props: {
            options: operator,
          },
        },
        {
          label: t("reportBi.settingsPane.conditionRules.value"),
          prop: "val",
        },
        {
          label: t("reportBi.settingsPane.conditionRules.fontColor"),
          prop: "color",
          mold: "color-picker",
        },
        {
          label: t("reportBi.settingsPane.conditionRules.backgroundColor"),
          prop: "bgColor",
          mold: "color-picker",
        },
      ];
    });

    const val = computed({
      get() {
        return props.modelValue;
      },
      set(value) {
        emit("update:modelValue", value);
      },
    });

    const idMap = computed(() => {
      return options.value.reduce((m, i) => {
        m[i.value] = i.label;
        return m;
      }, {});
    });

    const list = computed(() => {
      // 暂时只考虑指标样式
      const pickedIds = [
        ...(reportState.value?.rows || []),
        ...(reportState.value?.columns || []),
        ...(reportState.value?.measureList || []),
      ].map((i) => i.id);
      return options.value
        .filter((i) => pickedIds.includes(i.value))
        .map((i) => ({
          ...i,
          disabled: val.value.some((j: any) => j.id === i.value),
          command: i.value,
        }));
    });

    const handleCmd = (cmd: string) => {
      tempModel.value = {
        rules: [],
        id: cmd,
        ...(val.value.find((i: any) => i.id === cmd) || {}),
      };
      dialogVisible.value = true;
    };

    const handleSubmit = () => {
      const row = { id: tempModel.value.id, rules: tempModel.value.rules };
      const index = val.value.findIndex((i: any) => i.id === tempModel.value.id);
      if (index >= 0) {
        val.value.splice(index, 1, row);
      } else {
        val.value.push(row);
      }
      dialogVisible.value = false;
    };

    const deleteItem = (id) => {
      val.value = val.value.filter((i) => i.id !== id);
    };

    return () => {
      return (
        <>
          <kui-dropdown items={list.value} style="width: 100%" onCommand={handleCmd}>
            <kui-button icon={Plus} size="small" style="width: 100%">
              {t("reportBi.settingsPane.conditionRules.addConditionFormat")}
            </kui-button>
          </kui-dropdown>
          <div class="condition-rules-list">
            {val.value.map((i: any) => (
              <div class="condition-rules-list-item" key={i.id}>
                <div class="label">{idMap.value[i.id]}</div>
                <el-icon class="item-icon" color="#f04730" onClick={() => deleteItem(i.id)}>
                  <Delete />
                </el-icon>
                <el-icon class="item-icon" onClick={() => handleCmd(i.id)}>
                  <Edit />
                </el-icon>
              </div>
            ))}
          </div>
          <kui-dialog
            v-model={dialogVisible.value}
            title={t("reportBi.settingsPane.conditionRules.setConditionFormat")}
            ok-callback={handleSubmit}
          >
            <kui-table-edit
              items={items.value}
              data={tempModel.value?.rules || []}
            ></kui-table-edit>
          </kui-dialog>
        </>
      );
    };
  },
});
