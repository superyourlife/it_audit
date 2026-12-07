import { UserSelect, RoleSelect, DeptSelect, ConditionQuery } from "/@/projects/report-subject/components";
import { defineComponent, ref } from "vue";
import { Plus } from "@szkingdom.koca/icons-vue";
import {
  deleteRowPermission,
  enableRowPermissions,
  queryRowPermissions,
  saveRowPermission,
  queryAllParams,
  queryDicts,
} from "@/projects/report-subject/service";
import { ElMessage, ElMessageBox } from "element-plus";
import { transToBackendShape, transToFrontendShape } from "@/projects/report-subject/components/condition-query";
import "./index.scss";
import { useI18n } from "@szkingdom.koca/template/hooks";

function useProvide(props) {
  const allParams = ref<any[]>([]);
  const allDicts = ref<Record<string, any[]>>({});

  const getAllParams = async () => {
    const data = await queryAllParams(props.detail.id);
    allParams.value = data;
  };

  const getAllDicts = async () => {
    const data = await queryDicts();
    allDicts.value = data;
  };

  onBeforeMount(() => {
    getAllParams();
    getAllDicts();
  });

  provide("DICTS", allDicts);

  return {
    allParams,
  };
}

export default defineComponent({
  name: "RowConfigure",
  props: ["detail"],
  emits: ["update:detail"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const previewData: any = inject("PREVIEW_DATA");
    const ifOpen = ref(props.detail.rowPermissionFlag === "1");

    const tableData = ref<any[]>([]);
    const { allParams } = useProvide(props);

    const ruleTypeOpts = [
      { value: "DEPT", label: t("reportSubject.rowConfigure.ruleTypes.DEPT") },
      { value: "ROLE", label: t("reportSubject.rowConfigure.ruleTypes.ROLE") },
      { value: "USER", label: t("reportSubject.rowConfigure.ruleTypes.USER") },
    ];

    const tableItems = [
      {
        prop: "ruleDesc",
        label: t("reportSubject.rowConfigure.table.desc"),
      },
      {
        prop: "ruleType",
        label: t("reportSubject.rowConfigure.table.type"),
        formatter(row) {
          return ruleTypeOpts.find((item) => item.value === row.ruleType)?.label;
        },
      },
      {
        prop: "ruleRestrictedCn",
        label: t("reportSubject.rowConfigure.table.restricted"),
      },
      {
        prop: "whiteList",
        label: t("reportSubject.rowConfigure.table.whitelist"),
      },
      {
        type: "button",
        label: t("reportSubject.rowConfigure.table.operations"),
        width: 160,
        btns: [
          {
            text: t("reportSubject.rowConfigure.table.edit"),
            click(row) {
              formModel.value = { ...row };
              isCreate.value = false;
              visible.value = true;
            },
          },
          {
            text: t("reportSubject.rowConfigure.table.delete"),
            // color: "#ea2323",
            type: "danger",
            isText: true,
            click(row) {
              ElMessageBox.confirm(t("reportSubject.rowConfigure.table.confirmDelete"))
                .then(async () => {
                  await deleteRowPermission(row.id);
                  ElMessage.success(t("reportSubject.rowConfigure.table.deleteSuccess"));
                  await getPermissions();
                })
                .catch(() => {});
            },
          },
        ],
      },
    ];

    const onAddLine = () => {
      formModel.value = {};
      isCreate.value = true;
      visible.value = true;
    };

    const onSwitchChange = (val) => {
      val ? openPermissons() : closePermissions();
      emit("update:detail", {
        ...props.detail,
        rowPermissionFlag: val ? "1" : "0",
      });
    };

    const getPermissions = async () => {
      const data = await queryRowPermissions(props.detail.id);
      data.forEach((item) => {
        item.ruleCondition = [transToFrontendShape(JSON.parse(item.ruleCondition))];
        item.whiteList = item.whiteList.split(",");
        item.ruleRestricted = item.ruleRestricted.split(",");
      });
      tableData.value = data;
    };

    const openPermissons = async () => {
      await enableRowPermissions({
        id: props.detail.id,
        enable: true,
      });
      ElMessage.success(t("reportSubject.rowConfigure.enableSuccess"));

      await getPermissions();
    };

    const closePermissions = async () => {
      await enableRowPermissions({
        id: props.detail.id,
        enable: false,
      });
      ElMessage.success(t("reportSubject.rowConfigure.disableSuccess"));
    };

    const visible = ref(false);
    const formModel = ref<Record<string, any>>({});
    const isCreate = ref(false);
    const formItems = [
      {
        label: t("reportSubject.rowConfigure.form.desc"),
        prop: "ruleDesc",
        rules: [{ valid: "length[1,64]", trigger: "blur" }],
        required: true,
      },
      {
        label: t("reportSubject.rowConfigure.form.type"),
        prop: "ruleType",
        mold: "radio-group",
        options: ruleTypeOpts,
        required: true,
        onChange() {
          formModel.value.ruleRestricted = [];
        },
      },
      {
        label: t("reportSubject.rowConfigure.form.restricted"),
        prop: "ruleRestricted",
        required: true,
      },
      {
        label: t("reportSubject.rowConfigure.form.ruleCondition"),
        prop: "ruleCondition",
        required: true,
      },
      {
        label: t("reportSubject.rowConfigure.form.whitelist"),
        prop: "whiteList",
        required: true,
      },
    ];

    const formFieldArr = [
      {
        title: t("reportSubject.rowConfigure.form.ruleRowTitle"),
        propArr: ["ruleDesc", "ruleType", "ruleRestricted", "ruleCondition"],
      },
      {
        title: t("reportSubject.rowConfigure.form.ruleWhiteTitle"),
        propArr: ["whiteList"],
      },
    ];

    const confirmEdit = async () => {
      const saveForm = {
        ...formModel.value,
        subjectId: props.detail.id,
        ruleCondition: JSON.stringify(transToBackendShape(formModel.value.ruleCondition[0], allParams.value)),
        ruleRestricted: formModel.value.ruleRestricted.join(","),
        whiteList: (formModel.value.whiteList || []).join(","),
      };
      await saveRowPermission(saveForm);
      ElMessage.success(t("reportSubject.rowConfigure.saveSuccess"));
      visible.value = false;
      await getPermissions();
    };

    const cancelEdit = () => {
      visible.value = false;
    };

    onBeforeMount(() => {
      if (ifOpen.value) {
        getPermissions();
      }
    });

    return () => {
      return (
        <div class="rs-row-configure">
          <div class="switch">
            <kui-switch
              v-model={ifOpen.value}
              onChange={onSwitchChange}
            />
            <span class="switch-tip">{ifOpen.value ? t("reportSubject.rowConfigure.switchTipClose") : t("reportSubject.rowConfigure.switchTipOpen")}</span>
          </div>
          {ifOpen.value && (
            <div class="main">
              <div class="table-btns">
                <kui-button
                  type="default"
                  icon={Plus}
                  auth="13500010"
                  onClick={onAddLine}
                >
                  {t("reportSubject.rowConfigure.addPermission")}
                </kui-button>
              </div>
              <kui-table
                data={tableData.value}
                items={tableItems}
              />
            </div>
          )}
            <kui-drawer
              v-model={visible.value}
              title={t("reportSubject.rowConfigure.drawerTitleAdd")}
              size="60%"
              direction="rtl"
              class="edit-drawer"
              close-on-click-modal={false}
              close-on-press-escape={false}
            >
            {{
              default() {
                return (
                  <kui-form
                    ref="formRef"
                    model={formModel.value}
                    items={formItems}
                    field-arr={formFieldArr}
                    width="100%"
                    label-position="top"
                    inline={false}
                  >
                    {{
                      ruleRestricted() {
                        const ruleType = formModel.value.ruleType;
                        const restrictedCompMap = {
                          DEPT: DeptSelect,
                          ROLE: RoleSelect,
                          USER: UserSelect,
                        };
                        const Comp = restrictedCompMap[ruleType];

                        return <Comp v-model={formModel.value.ruleRestricted} />;
                      },
                      ruleCondition() {
                        return (
                          <ConditionQuery
                            v-model={formModel.value.ruleCondition}
                            fields={previewData?.value?.fields || []}
                            labelKey="sourceFieldName"
                            valueKey="id"
                          />
                        );
                      },
                      whiteList() {
                        return <UserSelect v-model={formModel.value.whiteList} />;
                      },
                    }}
                  </kui-form>
                );
              },
              footer() {
                return (
                  <div style="flex: auto">
                    <kui-button
                      type="default"
                      onClick={cancelEdit}
                    >
                      {t("reportSubject.rowConfigure.drawerCancel")}
                    </kui-button>
                    <kui-button
                      type="primary"
                      onClick={confirmEdit}
                    >
                      {t("reportSubject.rowConfigure.drawerConfirm")}
                    </kui-button>
                  </div>
                );
              },
            }}
          </kui-drawer>
        </div>
      );
    };
  },
});
