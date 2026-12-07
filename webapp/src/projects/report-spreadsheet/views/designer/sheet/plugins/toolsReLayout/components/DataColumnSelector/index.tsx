import { defineComponent, ref } from "vue";
import { IDialogService } from "@univerjs/ui";
import { ICommandService } from "@univerjs/core";
import { SetRangeValuesCommand } from "@univerjs/sheets";
import { INSERT_DATA_COLUMN_DIALOG_ID } from "../../commands/insertDataColumn";
import {
  createDataColumnCustomMetadata,
  getCurrentSelection,
  getCommandTarget,
} from "../../../../utils/";

import { queryDataSubjectFieldList } from "/@/projects/report-spreadsheet/views/designer/apis";
import { useI18n } from "@szkingdom.koca/template/hooks";
import {
  DATA_SETTING_OPTIONS,
  GROUP_TYPE_OPTIONS,
  SUMMARY_TYPE_OPTIONS,
} from "/@/projects/report-spreadsheet/views/designer/setting-panel/range-panel/tab-property/helper";
import DialogFooter from "/@/projects/report-spreadsheet/views/designer/components/dialogFooter";

const DataColumnSelector = defineComponent({
  name: "DataColumnSelector",
  props: ["accessor"],
  components: {},
  setup(props) {
    const subjectList = ref([]);
    const fieldList = ref<any>([]);
    const state = reactive<any>({
      model: {},
      type: "",
    });
    const { t } = useI18n();
    const init = async () => {
      const accessor = props.accessor;
      const target = getCommandTarget(accessor);
      if (!target) return;

      const custom = target.workbook.getCustomMetadata();
      subjectList.value = custom?.dataSubject || [];
      state.type = custom?.type;

      const range = getCurrentSelection(accessor);
      if (!range) return;

      const customMetadata = target?.worksheet?.getCell(range.startRow, range.startColumn)?.custom;
      if (!customMetadata) return;

      if (customMetadata.t !== "dataColumn") return;

      const [subjectId, fieldId] = customMetadata.v.split(".");
      state.model = {
        subjectId,
        fieldId,
        fieldName: customMetadata.label,
        dataSetting: customMetadata?.dataSetting?.type || "",
        groupType: customMetadata?.dataSetting?.groupType || "",
        summaryType: customMetadata?.dataSetting?.summaryType || "",
      };
      if (subjectId) {
        const { data } = await queryDataSubjectFieldList({ id: subjectId });
        fieldList.value = data;
      }
    };
    onMounted(() => {
      init();
    });

    const handleSubjectChange = async (val) => {
      state.model.fieldId = "";
      const { data } = await queryDataSubjectFieldList({ id: val });
      fieldList.value = data;
    };

    const formItems = computed(() =>
      [
        {
          label: t("menu.insert.dataSubject"),
          prop: "subjectId",
          required: true,
          mold: "select",
          moldProps: {
            options: subjectList.value,
            labelKey: "subjectName",
            valueKey: "id",
            filterable: true,
            size: "small",
            onSelectChange: handleSubjectChange,
          },
        },
        {
          label: t("menu.insert.field"),
          prop: "fieldId",
          required: true,
          mold: "select",
          moldProps: {
            options: fieldList.value,
            labelKey: "fieldName",
            valueKey: "id",
            filterable: true,
            size: "small",
          },
        },
        {
          label: t("menu.insert.dataSetting"),
          prop: "dataSetting",
          required: true,
          mold: "select",
          moldProps: {
            options:
              state.type == "group" ? DATA_SETTING_OPTIONS : DATA_SETTING_OPTIONS.slice(0, 1),
            size: "small",
          },
        },
        state.model.dataSetting == "group" && {
          label: t("menu.insert.groupType"),
          prop: "groupType",
          required: true,
          mold: "select",
          moldProps: {
            options: GROUP_TYPE_OPTIONS,
            size: "small",
          },
        },
        state.model.dataSetting == "summary" && {
          label: t("menu.insert.summaryType"),
          prop: "summaryType",
          required: true,
          mold: "select",
          moldProps: {
            options: SUMMARY_TYPE_OPTIONS,
            size: "small",
          },
        },
      ].filter(Boolean),
    );

    const confirm = () => {
      const accessor = props.accessor;
      const commandService = accessor.get(ICommandService);
      const target = getCommandTarget(accessor);
      if (!target) return false;

      const range = getCurrentSelection(accessor);
      const fieldName =
        fieldList.value.find((item) => item.id === state.model.fieldId)?.fieldName || "";
      commandService.syncExecuteCommand(SetRangeValuesCommand.id, {
        unitId: target.unitId,
        subUnitId: target.subUnitId,
        range,
        value: {
          v: fieldName,
          custom: createDataColumnCustomMetadata(
            state.model.subjectId,
            state.model.fieldId,
            fieldName,
            {
              dataSetting: {
                type: state.model.dataSetting,
                groupType: state.model.groupType,
                summaryType: state.model.summaryType,
              },
              expand: "v",
              leftParentType: "default",
              topParentType: "default",
            },
          ),
        },
      });

      close();
    };

    const close = () => {
      props.accessor.get(IDialogService).close(INSERT_DATA_COLUMN_DIALOG_ID);
    };

    return () => (
      <div class="data-column-selector">
        <kui-form
          model={state.model}
          items={formItems.value}
          label-width="120px"
          col-num={1}
          itemWidth="95%"
        />
        <DialogFooter okCallback={confirm} cancelCallback={close} />
      </div>
    );
  },
});

export default DataColumnSelector;
