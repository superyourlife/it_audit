import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent, toRaw, ref, reactive } from "vue";
import { ICommandService, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";
import DialogFooter from "/@/projects/report-spreadsheet/views/designer/components/dialogFooter";
import { SetRenameOperation, UNIVER_SHEET_RENAME_DIALOG_ID } from "../../commands/rename";
import { ParamsType } from "/@/projects/report-spreadsheet/views/designer/utils/param";
import { useItemRender } from "/@/projects/report-spreadsheet/views/designer/hooks/param";
import { queryDataSubjectFieldList } from "/@/projects/report-spreadsheet/views/designer/apis";

export default defineComponent({
  name: "Rename",
  props: ["accessor"],
  setup(props) {
    const { t } = useI18n();
    const state = reactive({
      model: {
        type: "",
        value: "",
        expandField: "",
      },
      dataSubject: [],
      type: "",
    });
    const formRef = ref();
    const { renderParamCon } = useItemRender();
    const items = computed(() => {
      return [
        {
          label: t("menu.rename.type"),
          prop: "type",
          mold: "select",
          options: [
            {
              label: t("menu.rename.string"),
              value: ParamsType.TEXT,
            },
            {
              label: t("menu.rename.expr"),
              value: ParamsType.EXPR,
            },
          ],
          size: "small",
          required: true,
          width: "100%",
          onSelectChange() {
            state.model.value = "";
          },
        },
        {
          label: t("menu.rename.value"),
          prop: "value",
          mold: "input",
          required: true,
          width: "100%",
          size: "small",
          paramType: state.model.type,
          showDataSubject: true,
        },
        state.type == "group" && {
          label: t("menu.rename.expand"),
          prop: "expandField",
          mold: "tree-select",
          clearable: true,
          width: "100%",
          size: "small",
          nodeKey: "code",
          labelKey: "name",
          moldProps: {
            props: {
              isLeaf: "leaf",
            },
          },
          lazy: true,
          load: async (node, resolve) => {
            if (node.level == 0) {
              nextTick(() => {
                resolve(state.dataSubject);
              });
            } else if (node.level == 1) {
              const { data } = await queryDataSubjectFieldList({ id: node.data.code });
              resolve(
                data.map((item) => {
                  return {
                    ...item,
                    name: item.fieldName,
                    code: `${node.data.code}.${item.id}`,
                    leaf: true,
                  };
                }),
              );
            }
          },
        },
      ].filter(Boolean);
    });
    onMounted(() => {
      const { accessor } = props;
      const univerInstanceService = accessor.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return;

      const custom = target.worksheet.getCustomMetadata();
      if (custom?.name) {
        state.model = custom.name;
      } else {
        state.model = {
          type: ParamsType.TEXT,
          value: target.worksheet.getName(),
          expandField: "",
        };
      }

      const workbookCustom = target.workbook.getCustomMetadata();
      if (workbookCustom?.dataSubject) {
        state.dataSubject = workbookCustom.dataSubject.map((item) => {
          return {
            code: item.id,
            name: item.subjectName,
          };
        });
      }
      state.type = workbookCustom?.type;
    });
    const handleOk = () => {
      formRef.value.validate((res) => {
        if (res) {
          const { accessor } = props;
          const commandService = accessor.get(ICommandService);
          commandService.executeCommand(SetRenameOperation.id, toRaw(state.model));
          handleCancel();
        }
      });
    };
    const handleCancel = () => {
      props.accessor.get(IDialogService).close(UNIVER_SHEET_RENAME_DIALOG_ID);
    };
    return () => {
      return (
        <div class="rename">
          <kui-form
            ref={formRef}
            model={state.model}
            items={items.value}
            itemWidth="100%"
            labelWidth={120}
            size="small"
            v-slots={{
              value() {
                return renderParamCon(items.value[1], state.model, null, null, 1);
              },
            }}
          ></kui-form>
          <DialogFooter okCallback={handleOk} cancelCallback={handleCancel} />
        </div>
      );
    };
  },
});
