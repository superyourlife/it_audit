import { defineComponent, inject, computed, ref } from "vue";
import { Plus, Edit, Delete } from "@szkingdom.koca/icons-vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import RedirectTreeSelect from "/@/projects/report-base/redirect/tree-select";

import "./index.scss";

export default defineComponent({
  name: "RedirectRules",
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
    const selectOptions = ref<any>([]);
    const tempModel = ref<any>({});
    const dialogVisible = ref(false);
    const typeOptions = [
      { label: t("reportBi.settingsPane.redirectRules.internalResource"), value: "internal" },
      { label: t("reportBi.settingsPane.redirectRules.externalLink"), value: "external" },
    ];
    const openTypeOptions = [
      { label: t("reportBi.settingsPane.redirectRules.newTab"), value: "_blank" },
      { label: t("reportBi.settingsPane.redirectRules.currentWindow"), value: "_self" },
    ];
    const paramsTypeOptions = [
      { label: t("reportBi.settingsPane.redirectRules.value"), value: "value" },
      { label: t("reportBi.settingsPane.redirectRules.referenceField"), value: "ref" },
    ];
    const tableItems = computed(() => {
      return [
        {
          label: t("reportBi.settingsPane.redirectRules.paramName"),
          prop: "name",
        },
        {
          label: t("reportBi.settingsPane.redirectRules.type"),
          prop: "type",
        },
        {
          label: t("reportBi.settingsPane.redirectRules.value"),
          prop: "val",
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

    const editOptions = computed(() => {
      return list.value.map((i: any) => ({ ...i, disabled: false }));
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
        id: cmd,
        type: "internal",
        openType: "_blank",
        targetUrl: "",
        params: [],
        ...(val.value.find((i: any) => i.id === cmd) || {}),
      };
      dialogVisible.value = true;
    };

    const handleSubmit = () => {
      const row = { id: tempModel.value.id, ...tempModel.value };
      const index = val.value.findIndex((i: any) => i.id === tempModel.value.id);
      if (index >= 0) {
        val.value.splice(index, 1, row);
      } else {
        val.value.push(row);
      }
      dialogVisible.value = false;
    };

    const deleteItem = (id) => {
      val.value = val.value.filter((i: any) => i.id !== id);
    };

    const handleChangeType = () => {
      tempModel.value = {
        id: tempModel.value.id,
        type: tempModel.value.type,
        openType: "_blank",
        targetUrl: "",
        params: [],
      };
    };

    return () => {
      return (
        <>
          <kui-dropdown items={list.value} style="width: 100%" onCommand={handleCmd}>
            <kui-button icon={Plus} size="small" style="width: 100%">
              {t("reportBi.settingsPane.redirectRules.addRedirectRule")}
            </kui-button>
          </kui-dropdown>
          <div class="redirect-rules-list">
            {val.value.map((i: any) => (
              <div class="redirect-rules-list-item" key={i.id}>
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
            title={t("reportBi.settingsPane.redirectRules.setRedirectRule")}
            ok-callback={handleSubmit}
          >
            <kui-form inline={false} label-width={120}>
              <kui-form-item label={t("reportBi.settingsPane.redirectRules.type")}>
                <kui-radio-group
                  options={typeOptions}
                  v-model={tempModel.value.type}
                  onChange={handleChangeType}
                />
              </kui-form-item>
              <kui-form-item label={t("reportBi.settingsPane.redirectRules.openMode")}>
                <kui-radio-group options={openTypeOptions} v-model={tempModel.value.openType} />
              </kui-form-item>
              <kui-form-item label={t("reportBi.settingsPane.redirectRules.redirectTo")}>
                {tempModel.value.type === "external" ? (
                  <kui-input options={openTypeOptions} v-model={tempModel.value.targetUrl} />
                ) : (
                  <RedirectTreeSelect
                    v-model={tempModel.value.targetUrl}
                    onParamsChange={(v) => (selectOptions.value = v)}
                  />
                )}
              </kui-form-item>
              <kui-form-item label={t("reportBi.settingsPane.redirectRules.passValueToTarget")}>
                <kui-table-edit
                  style="width: 100%"
                  showOverflowTooltip={false}
                  items={tableItems.value}
                  v-model={tempModel.value.params}
                >
                  {{
                    name_edit: (obj) => {
                      return (
                        <kui-select
                          v-model={obj.name}
                          options={selectOptions.value}
                          labelKey="name"
                          valueKey="code"
                          width="100px"
                          clearable={true}
                          allow-create
                          filterable={true}
                        />
                      );
                    },
                    type_edit: (obj) => {
                      return (
                        <kui-select
                          v-model={obj.type}
                          options={paramsTypeOptions}
                          onChange={() => (obj.val = "")}
                          width="100px"
                        />
                      );
                    },
                    val_edit: (obj) => {
                      if (obj.type === "ref") {
                        return (
                          <kui-select v-model={obj.val} options={editOptions.value} width="100px" />
                        );
                      }
                      return <kui-input v-model={obj.val} width="100px" />;
                    },
                  }}
                </kui-table-edit>
              </kui-form-item>
            </kui-form>
          </kui-dialog>
        </>
      );
    };
  },
});
