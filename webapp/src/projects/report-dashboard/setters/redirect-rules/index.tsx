import { defineComponent, inject, computed, ref } from "vue";
import { Plus, Edit, Delete } from "@szkingdom.koca/icons-vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import RedirectTreeSelect from "/@/projects/report-base/redirect/tree-select";
import { useFields } from "@/projects/report-dashboard/utils";
import "./index.scss";

export default defineComponent({
  name: "RedirectRules",
  props: {
    modelValue: {
      type: Array,
      default: () => [],
    },
    redirectAnchorOptions: {
      type: Array,
      default: () => [],
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const rootModel = inject<any>("rootModel");
    const datasetRef = computed(() => {
      return {
        id: rootModel?.value?.datasetId,
      };
    });
    const { optionsList } = useFields(datasetRef);
    const selectOptions = ref<any>([]);
    const tempModel = ref<any>({});
    const dialogVisible = ref(false);
    const typeOptions = [
      {
        label: t("reportDashboard.settingsPane.redirectRules.internalResource"),
        value: "internal",
      },
      { label: t("reportDashboard.settingsPane.redirectRules.externalLink"), value: "external" },
    ];
    const openTypeOptions = [
      { label: t("reportDashboard.settingsPane.redirectRules.newTab"), value: "_blank" },
      { label: t("reportDashboard.settingsPane.redirectRules.currentWindow"), value: "_self" },
    ];
    const paramsTypeOptions = [
      { label: t("reportDashboard.settingsPane.redirectRules.value"), value: "value" },
      { label: t("reportDashboard.settingsPane.redirectRules.referenceField"), value: "ref" },
    ];
    const tableItems = computed(() => {
      return [
        {
          label: t("reportDashboard.settingsPane.redirectRules.paramName"),
          prop: "name",
        },
        {
          label: t("reportDashboard.settingsPane.redirectRules.type"),
          prop: "type",
        },
        {
          label: t("reportDashboard.settingsPane.redirectRules.value"),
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

    const idMap = computed(() => {
      return (props.redirectAnchorOptions as any[]).reduce((m, i) => {
        m[i.value] = i.label;
        return m;
      }, {});
    });

    const list = computed(() => {
      const pickedSet = new Set(val.value.map((i: any) => i.value));
      return (props.redirectAnchorOptions as any[]).map((i) => ({
        ...i,
        disabled: pickedSet.has(i.value),
        command: i.value,
      }));
    });

    const handleCmd = (cmd: string) => {
      tempModel.value = {
        value: cmd,
        type: "internal",
        openType: "_blank",
        targetUrl: "",
        params: [],
        ...(val.value.find((i: any) => i.value === cmd) || {}),
      };
      dialogVisible.value = true;
    };

    const handleSubmit = () => {
      const row = { value: tempModel.value.value, ...tempModel.value };
      const index = val.value.findIndex((i: any) => i.value === tempModel.value.value);
      if (index >= 0) {
        val.value.splice(index, 1, row);
      } else {
        val.value.push(row);
      }
      dialogVisible.value = false;
    };

    const deleteItem = (value) => {
      val.value = val.value.filter((i: any) => i.value !== value);
    };

    const handleChangeType = () => {
      tempModel.value = {
        value: tempModel.value.value,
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
              {t("reportDashboard.settingsPane.redirectRules.addRedirectRule")}
            </kui-button>
          </kui-dropdown>
          <div class="redirect-rules-list">
            {val.value.map((i: any) => (
              <div class="redirect-rules-list-item" key={i.value}>
                <div class="label">{idMap.value[i.value]}</div>
                <el-icon class="item-icon" color="#f04730" onClick={() => deleteItem(i.value)}>
                  <Delete />
                </el-icon>
                <el-icon class="item-icon" onClick={() => handleCmd(i.value)}>
                  <Edit />
                </el-icon>
              </div>
            ))}
          </div>
          <kui-dialog
            v-model={dialogVisible.value}
            title={t("reportDashboard.settingsPane.redirectRules.setRedirectRule")}
            ok-callback={handleSubmit}
          >
            <kui-form inline={false} label-width={120}>
              <kui-form-item label={t("reportDashboard.settingsPane.redirectRules.type")}>
                <kui-radio-group
                  options={typeOptions}
                  v-model={tempModel.value.type}
                  onChange={handleChangeType}
                />
              </kui-form-item>
              <kui-form-item label={t("reportDashboard.settingsPane.redirectRules.openMode")}>
                <kui-radio-group options={openTypeOptions} v-model={tempModel.value.openType} />
              </kui-form-item>
              <kui-form-item label={t("reportDashboard.settingsPane.redirectRules.redirectTo")}>
                {tempModel.value.type === "external" ? (
                  <kui-input options={openTypeOptions} v-model={tempModel.value.targetUrl} />
                ) : (
                  <RedirectTreeSelect
                    v-model={tempModel.value.targetUrl}
                    onParamsChange={(v) => (selectOptions.value = v)}
                  />
                )}
              </kui-form-item>
              <kui-form-item
                label={t("reportDashboard.settingsPane.redirectRules.passValueToTarget")}
              >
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
                          <kui-select
                            v-model={obj.val}
                            options={optionsList.value}
                            label-key="label"
                            value-key="label"
                            width="100px"
                            allow-create
                            filterable={true}
                          />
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
