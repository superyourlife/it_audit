import { UserSelect, RoleSelect, DeptSelect } from "/@/projects/report-subject/components";
import { defineComponent, ref } from "vue";
import { Plus, Search, Setting } from "@szkingdom.koca/icons-vue";
import {
  enableColumnPermissions,
  queryColumnPermissions,
  saveColumnPermission,
  deleteColumnPermission,
} from "/@/projects/report-subject/service/subject-permission";
import { ElMessage, ElMessageBox } from "element-plus";
import { cloneDeep, pick } from "lodash-es";
import "./index.scss";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "ColumnConfigure",
  props: ["detail"],
  emits: ["update:detail"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const previewData: any = inject("PREVIEW_DATA");
    const ifOpen = ref(props.detail.columnPermissionFlag === "1");
    const tableData = ref<any[]>([]);
    const tableRef = ref();
    const operationFormRefs = ref<Record<string, any>>({});

    const ruleTypeOpts = [
      { value: "DEPT", label: t("reportSubject.columnConfigure.ruleTypes.DEPT") },
      { value: "ROLE", label: t("reportSubject.columnConfigure.ruleTypes.ROLE") },
      { value: "USER", label: t("reportSubject.columnConfigure.ruleTypes.USER") },
    ];

    const tableItems = [
      {
        prop: "ruleDesc",
        label: t("reportSubject.columnConfigure.table.desc"),
      },
      {
        prop: "ruleType",
        label: t("reportSubject.columnConfigure.table.type"),
        formatter(row) {
          return ruleTypeOpts.find((item) => item.value === row.ruleType)?.label;
        },
      },
      {
        prop: "ruleRestrictedCn",
        label: t("reportSubject.columnConfigure.table.restricted"),
      },
      {
        prop: "whiteList",
        label: t("reportSubject.columnConfigure.table.whitelist"),
      },
      {
        type: "button",
        label: t("reportSubject.columnConfigure.table.operations"),
        width: 160,
        btns: [
          {
            text: t("reportSubject.columnConfigure.table.edit"),
            click(row) {
              formModel.value = { ...row };
              isCreate.value = false;
              visible.value = true;
            },
          },
          {
            text: t("reportSubject.columnConfigure.table.delete"),
            type: "danger",
            isText: true,
            click(row) {
              ElMessageBox.confirm(t("reportSubject.columnConfigure.table.confirmDelete"))
                .then(async () => {
                  await deleteColumnPermission(row.id);
                  ElMessage.success(t("reportSubject.columnConfigure.table.deleteSuccess"));
                  await getPermissions();
                })
                .catch(() => {});
            },
          },
        ],
      },
    ];

    const onAddLine = () => {
      formModel.value = {
        fieldsConf: cloneDeep(previewData.value?.fields || []),
      };
      isCreate.value = true;
      visible.value = true;
    };

    const onSwitchChange = (val) => {
      val ? openPermissons() : closePermissions();
      emit("update:detail", {
        ...props.detail,
        columnPermissionFlag: val ? "1" : "0",
      });
    };

    const buildFieldsConf = (allFields, fieldsConf) => {
      const result = cloneDeep(allFields);
      const fieldsConfMap = new Map();

      fieldsConf.forEach((conf) => {
        fieldsConfMap.set(conf.fieldId, conf);
      });

      result.forEach((i) => {
        if (fieldsConfMap.has(i.id)) {
          const conf = fieldsConfMap.get(i.id);
          Object.assign(i, conf);
        }
      });

      return result;
    };

    const getPermissions = async () => {
      const data = await queryColumnPermissions(props.detail.id);
      data.forEach((item) => {
        item.fieldsConf = buildFieldsConf(previewData.value.fields || [], item.fieldsConf);
        item.whiteList = item.whiteList.split(",");
        item.ruleRestricted = item.ruleRestricted.split(",");
      });
      tableData.value = data;
    };

    const openPermissons = async () => {
      await enableColumnPermissions({
        id: props.detail.id,
        enable: true,
      });
      ElMessage.success(t("reportSubject.columnConfigure.enableSuccess"));

      await getPermissions();
    };

    const closePermissions = async () => {
      await enableColumnPermissions({
        id: props.detail.id,
        enable: false,
      });
      ElMessage.success(t("reportSubject.columnConfigure.disableSuccess"));
    };

    const visible = ref(false);
    const formModel = ref<Record<string, any>>({});
    const isCreate = ref(false);
    const searchStr = ref("");
    const formItems = [
      {
        label: t("reportSubject.columnConfigure.form.desc"),
        prop: "ruleDesc",
        rules: [{ valid: "length[1,64]", trigger: "blur" }],
        required: true,
      },
      {
        label: t("reportSubject.columnConfigure.form.type"),
        prop: "ruleType",
        mold: "radio-group",
        options: ruleTypeOpts,
        required: true,
        onChange() {
          formModel.value.ruleRestricted = [];
        },
      },
      {
        label: t("reportSubject.columnConfigure.form.restricted"),
        prop: "ruleRestricted",
        required: true,
      },
      {
        label: t("reportSubject.columnConfigure.form.fieldsConf"),
        prop: "fieldsConf",
        required: true,
      },
      {
        label: t("reportSubject.columnConfigure.form.whitelist"),
        prop: "whiteList",
        required: true,
      },
    ];

    const formFieldArr = [
      {
        title: t("reportSubject.columnConfigure.form.ruleColTitle"),
        propArr: ["ruleDesc", "ruleType", "ruleRestricted", "fieldsConf"],
      },
      {
        title: t("reportSubject.columnConfigure.form.ruleWhiteTitle"),
        propArr: ["whiteList"],
      },
    ];

    // const fieldsConfSelectionIds = ref<any[]>([]);
    // const onFieldsConfSelectionChange = (selection) => {
    //   fieldsConfSelectionIds.value = selection.map((i) => i.id);
    // };
    const fieldsConfItems = [
      // { type: "selection" },
      {
        prop: "fieldName",
        label: t("reportSubject.fieldsList.fieldName"),
      },
      {
        prop: "rule",
        label: t("reportSubject.columnConfigure.sensitive.position"),
        "render-cell": (row: Record<string, any>) => {
          const { operateType, shieldType, shieldNum } = row;
          if (!operateType) {
            return t("reportSubject.columnConfigure.sensitive.normal");
          } else if (operateType === "FORBIDDEN") {
            return <div style="color: #b5adadf0;">{t("reportSubject.columnConfigure.sensitive.invisible")}</div>;
          } else if (operateType === "DESENSITIVE") {
            if (shieldType === "FRONT") {
              return `${"*".repeat(shieldNum)}X`;
            } else if (shieldType === "MID") {
              return `X${"*".repeat(shieldNum)}X`;
            } else {
              return `X${"*".repeat(shieldNum)}`;
            }
          }
        },
      },
      {
        prop: "operations",
        label: t("reportSubject.columnConfigure.table.operations"),
        "render-cell": (row: Record<string, any>) => {
          // const isDisabled =  !fieldsConfSelectionIds.value.includes(row.id);
          const isDisabled = false;

          const confirmShield = () => {
            operationFormRefs.value[row.id]?.validate().then((valid) => {
              if (valid) {
                row.shieldType = row.tempShieldType;
                row.shieldNum = row.tempShieldNum;
                row.__show = false;
              }
            });
          };

          const cancelShield = () => {
            operationFormRefs.value[row.id]?.clearValidate();
            row.tempShieldType = row.shieldType;
            row.tempShieldNum = row.shieldNum;
            row.__show = false;
          };
          const reset = () => {
            if (operationFormRefs.value[row.id]) {
              operationFormRefs.value[row.id]?.clearValidate();
            }
            row.operateType = "";
            row.shieldType = "";
            row.shieldNum = "";
            row.tempShieldType = "";
            row.tempShieldNum = "";
            row.__show = false;
          };
          // const onClick = (e: MouseEvent) => {
          //   // e.stopPropagation();
          //   // e.preventDefault();
          //   tableRef.value?.toggleRowSelection(row);
          //   // nextTick(() => {
          //   //   debugger;
          //   //   tableRef.value?.toggleRowSelection(row, true);
          //   // });
          // };

          return (
            <div class="rule-operations">
              <kui-radio-group
                v-model={row.operateType}
                size="small"
                disabled={isDisabled}
              >
                <kui-radio
                  label="FORBIDDEN"
                  onChange={(val) => {
                    if (val) {
                      cancelShield();
                    }
                  }}
                >
                  {t("reportSubject.columnConfigure.sensitive.forbid")}
                </kui-radio>
                <kui-radio label="DESENSITIVE">
                  <div class="sensitive-radio">
                    <div class="sensitive-label">{t("reportSubject.columnConfigure.sensitive.desensitive")}</div>
                    <kui-popover
                      visible={row.__show}
                      placement="bottom"
                      width={400}
                      trigger="click"
                      teleported
                      disabled={isDisabled && row.operateType !== "DESENSITIVE"}
                    >
                      {{
                        reference() {
                          return (
                            <kui-icon
                              size={12}
                              onClick={() => {
                                row.tempShieldType = row.shieldType;
                                row.tempShieldNum = row.shieldNum;
                                row.__show = true;
                              }}
                            >
                              <Setting />
                            </kui-icon>
                          );
                        },
                        default() {
                          const items = [
                            {
                              mold: "select",
                              prop: "tempShieldType",
                              label: t("reportSubject.columnConfigure.sensitive.position"),
                              required: true,
                              disabled: false,
                              options: [
                                { value: "FRONT", label: t("reportSubject.columnConfigure.sensitive.front") },
                                { value: "MID", label: t("reportSubject.columnConfigure.sensitive.mid") },
                                { value: "BACK", label: t("reportSubject.columnConfigure.sensitive.back") },
                              ],
                              width: "220px",
                            },
                            {
                              mold: "number",
                              prop: "tempShieldNum",
                              label: t("reportSubject.columnConfigure.sensitive.minShieldNum"),
                              required: true,
                              min: 1,
                              max: 1000,
                              width: "220px",
                              disabled: false,
                            },
                          ];
                          return (
                            <div>
                              <kui-form
                                ref={(el) => (operationFormRefs.value[row.id] = el)}
                                model={row}
                                items={items}
                                label-width="120px"
                              />
                              <div style={{ textAlign: "right" }}>
                                <kui-button
                                  type="default"
                                  size="small"
                                  onClick={cancelShield}
                                >
                                  {t("reportSubject.columnConfigure.sensitive.cancel")}
                                </kui-button>
                                <kui-button
                                  type="primary"
                                  size="small"
                                  onClick={confirmShield}
                                >
                                  {t("reportSubject.columnConfigure.sensitive.confirm")}
                                </kui-button>
                              </div>
                            </div>
                          );
                        },
                      }}
                    </kui-popover>
                  </div>
                </kui-radio>
              </kui-radio-group>
              <kui-button
                size="small"
                type="default"
                class="reset"
                onClick={reset}
              >
                {t("reportSubject.columnConfigure.sensitive.reset")}
              </kui-button>
            </div>
          );
        },
      },
    ];

    const confirmEdit = async () => {
      const saveForm: Record<string, any> = {
        ...formModel.value,
        subjectId: props.detail.id,
        ruleRestricted: formModel.value.ruleRestricted.join(","),
        whiteList: formModel.value.whiteList.join(","),
      };

      saveForm.fieldsConf = saveForm.fieldsConf
        .map((item) => {
          const temp = {
            ...item,
            fieldId: item.id,
          };

          return pick(temp, ["fieldId", "operateType", "shieldType", "shieldNum"]);
        })
        .filter((i) => i.operateType);

      await saveColumnPermission(saveForm);
      ElMessage.success(t("reportSubject.columnConfigure.saveSuccess"));
      visible.value = false;
      await getPermissions();
    };

    const cancelEdit = () => {
      // 关闭抽屉前，将所有fieldsConf中的__show设置为false来关闭popover
      if (formModel.value.fieldsConf && Array.isArray(formModel.value.fieldsConf)) {
        formModel.value.fieldsConf.forEach((item) => {
          if (item) {
            item.__show = false;
          }
        });
      }
      visible.value = false;
    };

    onBeforeMount(() => {
      if (ifOpen.value) getPermissions();
    });

    return () => {
      return (
        <div class="rs-col-configure">
          <div class="switch">
            <kui-switch
              v-model={ifOpen.value}
              onChange={onSwitchChange}
            />
            <span class="switch-tip">{ifOpen.value ? t("reportSubject.columnConfigure.switchTipClose") : t("reportSubject.columnConfigure.switchTipOpen")}</span>
          </div>
          {ifOpen.value && (
            <div class="main">
              <div class="table-btns">
                <kui-button
                  type="default"
                  auth="13500010"
                  icon={Plus}
                  onClick={onAddLine}
                >
                  {t("reportSubject.columnConfigure.addPermission")}
                </kui-button>
              </div>
              <kui-table
                data={tableData.value}
                border
                items={tableItems}
              />
            </div>
          )}
          <kui-drawer
            v-model={visible.value}
            title={`${isCreate.value ? t("reportSubject.columnConfigure.drawerTitleAdd") : t("reportSubject.columnConfigure.drawerTitleEdit")}`}
            size="60%"
            direction="rtl"
            close-on-click-modal={false}
            close-on-press-escape={false}
            show-close={false}
          >
            {{
              default() {
                return (
                  <kui-form
                    ref="formRef"
                    class="col-configure-form"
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
                      fieldsConf() {
                        const filterData = (formModel.value.fieldsConf || []).filter((i) => {
                          return i.fieldName.includes(searchStr.value) || i.sourceFieldName.includes(searchStr.value);
                        });
                        return (
                          <div style="width: 100%;">
                            <div class="search">
                              <kui-input
                                v-model={searchStr.value}
                                placeholder={t("reportSubject.columnConfigure.form.searchFieldPlaceholder")}
                                suffix-icon={Search}
                                width="200px"
                              />
                            </div>
                            <kui-table
                              ref={tableRef}
                              data={filterData}
                              items={fieldsConfItems}
                              // onSelectionChange={onFieldsConfSelectionChange}
                              height="300px"
                              min-width="100%"
                            />
                          </div>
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
                      {t("reportSubject.columnConfigure.drawerCancel")}
                    </kui-button>
                    <kui-button
                      type="primary"
                      onClick={confirmEdit}
                    >
                      {t("reportSubject.columnConfigure.drawerConfirm")}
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
