import { defineComponent, reactive, ref, computed, watch, onMounted } from "vue";
import { CellValueType, ICommandService } from "@univerjs/core";
import { checkCellValueType, SetRangeValuesCommand } from "@univerjs/sheets";
import SvgIcon from "/@/projects/report-spreadsheet/components/svg-icon";
import { SelectSetter, SetterItem, InputSetter } from "../../setters";
import { SelectionType, useSettingContext } from "../../context";
import { getCommandTarget } from "../../../sheet/utils";
import {
  DATA_SETTING_OPTIONS,
  GROUP_TYPE_OPTIONS,
  INSERT_TYPES_OPTIONS,
  PRESET_FORMATTER,
  SUMMARY_TYPE_OPTIONS,
  tabPropertyHelper,
} from "./helper";
import {
  getCell,
  insertFormula,
  insertSlashHeader,
  setCellCustomMetadata,
  setCellFormatter,
  setCellValue,
  translateCellType,
} from "../../../utils/cell";
import { queryDataSubjectFieldList } from "../../../apis";
import { useI18n } from "@szkingdom.koca/template/hooks";
import ExpressionInput from "../../../components/expression-input";
import InsertImage from "../../../components/insert-image";
import "./index.scss";
import FormatPanel from "../../../components/format-panel";
import { cloneDeep } from "lodash-es";
import { useListener } from "../../../hooks/useListener";
import { useFont } from "../../../hooks/useFont";

export default defineComponent({
  name: "TabProperty",
  setup() {
    const context = useSettingContext();
    const state = reactive<any>({
      model: {},
      fieldList: [],
      insertImageVis: false,
      formatVis: false,
      type: "",
    });

    const dataSubjectList = ref<any>([]);

    const { fontList } = useFont();

    const { t } = useI18n();
    const showFormat = computed(() => {
      const insertType = state.model.insertType;
      return insertType != "slashHeader" && insertType != "image" && state.model.formatter;
    });

    const init = () => {
      const injector = context.univer.__getInjector();
      const target = getCommandTarget(injector);
      if (!target) return;
      const custom = target.workbook.getCustomMetadata();
      dataSubjectList.value = custom?.dataSubject || [];
    };
    onMounted(() => {
      init();
      updateModel();
    });

    const commonSetDataColumnMetadata = () => {
      setCellCustomMetadata(context, tabPropertyHelper.dataColumn.save(state.model));
    };

    const eventHandlers = {
      insertType: (val) => {
        const typeChange = tabPropertyHelper[val]?.typeChange;
        if (typeChange) {
          state.model = typeChange(val);
        }
      },
      format: (val) => {
        console.log(val);
      },
      text(val) {
        const injector = context.univer.__getInjector();
        const commandService = injector.get(ICommandService);
        const range = context.selections[0];
        const target = getCommandTarget(injector);
        if (!target) return;

        commandService.syncExecuteCommand(SetRangeValuesCommand.id, {
          unitId: target.unitId,
          subUnitId: target.subUnitId,
          range,
          value: {
            v: val,
          },
        });
      },
      header(val) {
        setCellCustomMetadata(context, {
          header: val,
        });
      },
      formula(val) {
        insertFormula(context.univer.__getInjector(), val);
      },
      image() {
        state.insertImageVis = true;
      },
      subjectId: async (val) => {
        state.model.fieldId = "";
        const { data } = await queryDataSubjectFieldList({ id: val });
        state.fieldList = data;
      },
      fieldId: (val) => {
        if (val) {
          const field = state.fieldList.find((f) => f.id == val);
          state.model.fieldName = field?.fieldName;
          // 设置v
          setCellValue(context, field?.fieldName);
          // 默认为列表
          state.model.dataSetting = "list";
          commonSetDataColumnMetadata();
          // 设置默认扩展（向下）
          setCellCustomMetadata(context, {
            expand: "v",
            leftParentType: "default",
            topParentType: "default",
          });
        }
      },
      dataSetting: (val) => {
        commonSetDataColumnMetadata();
      },
      groupType: (val) => {
        commonSetDataColumnMetadata();
      },
      summaryType: (val) => {
        commonSetDataColumnMetadata();
      },
      slashText(val) {
        if (val) {
          insertSlashHeader(
            context.univer.__getInjector(),
            val,
            state.model.orientation,
            state.model.lightFont,
            state.model.boldFont,
          );
        }
      },
      slashOrient(val) {
        insertSlashHeader(
          context.univer.__getInjector(),
          state.model.text,
          val,
          state.model.lightFont,
          state.model.boldFont,
        );
      },
      slashFontFile(val) {
        state.model.lightFont = val;
        insertSlashHeader(
          context.univer.__getInjector(),
          state.model.text,
          state.model.orientation,
          val,
          state.model.boldFont,
        );
      },
      slashBoldFontFile(val) {
        state.model.boldFont = val;
        insertSlashHeader(
          context.univer.__getInjector(),
          state.model.text,
          state.model.orientation,
          state.model.lightFont,
          val,
        );
      },
      formatChange(val) {
        const options = [];
        PRESET_FORMATTER.forEach((item) => options.push(...item.options));
        const formatter: any = options.find((f) => f.preset == val);
        state.model.formatter = cloneDeep(formatter);

        const { selections } = context;
        const worksheet = context.univerAPI.getActiveWorkbook().getActiveSheet().getSheet();
        const extra: any = [];
        for (let i = 0; i < selections.length; i++) {
          const { startRow, startColumn, endRow, endColumn } = selections[i];
          const row: any = {};

          for (let r = startRow; r <= endRow; r++) {
            const col: any = {};
            for (let c = startColumn; c <= endColumn; c++) {
              const cell = worksheet.getCell(r, c);
              if (!cell.f) {
                col[c] = CellValueType.STRING;
              }
            }
            row[r] = col;
          }
          extra.push(row);
        }
        setCellFormatter(
          context,
          {
            formatter: cloneDeep(formatter),
          },
          extra,
        );
      },
      formatClear() {
        const cell = getCell(context);
        setCellCustomMetadata(
          context,
          {
            formatter: null,
          },
          {
            t: checkCellValueType(cell.v),
          },
        );
      },
      saveFormatter(formatter) {
        const { selections } = context;
        const worksheet = context.univerAPI.getActiveWorkbook().getActiveSheet().getSheet();
        const extra: any = [];
        for (let i = 0; i < selections.length; i++) {
          const { startRow, startColumn, endRow, endColumn } = selections[i];
          const row: any = {};

          for (let r = startRow; r <= endRow; r++) {
            const col: any = {};
            for (let c = startColumn; c <= endColumn; c++) {
              const cell = worksheet.getCell(r, c);
              if (!cell.f) {
                col[c] = CellValueType.STRING;
              }
            }
            row[r] = col;
          }
          extra.push(row);
        }
        setCellFormatter(
          context,
          {
            formatter,
          },
          extra,
        );
      },
      refreshSlashHeader() {
        const { text, orientation, lightFont, boldFont } = state.model;
        if (text && orientation) {
          insertSlashHeader(context.univer.__getInjector(), text, orientation, lightFont, boldFont);
        }
      },
      tipChange(val) {
        setCellCustomMetadata(context, {
          tips: val,
        });
      },
    };

    const updateModel = () => {
      if (context.selections && context.selectionsInfo?.type == SelectionType.CELL) {
        const cell = getCell(context);
        const type = translateCellType(cell);
        if (type) {
          tabPropertyHelper[type]?.init(cell, state);
        } else {
          state.model = {
            insertType: "text",
            formatter: {
              preset: "",
            },
            tips: "",
            header: cell.custom?.header,
            uid: cell.custom?.uid,
          };
        }

        const injector = context.univer.__getInjector();
        const target = getCommandTarget(injector);
        if (!target) return;
        const custom = target.workbook.getCustomMetadata();
        state.type = custom?.type;
      }
    };

    useListener(context.univerAPI, updateModel);

    watch(() => context.selections, updateModel);

    return () => {
      const { model } = state;
      return (
        <kui-collapse class="tab-property">
          {context.selectionsInfo?.type == SelectionType.CELL ? (
            <div>
              <SetterItem title={t("attr.property.insertType")}>
                <SelectSetter
                  v-model={model.insertType}
                  options={INSERT_TYPES_OPTIONS}
                  onSelectChange={eventHandlers.insertType}
                >
                  {{
                    customOption(item) {
                      return (
                        <div style="display: flex; align-items: center">
                          <SvgIcon name={item.iconName} style="margin-right: 4px" />
                          <span>{item.label}</span>
                        </div>
                      );
                    },
                  }}
                </SelectSetter>
              </SetterItem>
              {model.insertType == "text" && (
                <>
                  <SetterItem title={t("attr.property.text")}>
                    <InputSetter v-model={model.text} onChange={eventHandlers.text} />
                  </SetterItem>
                  <SetterItem>
                    <kui-checkbox
                      v-model={model.header}
                      label={t("attr.property.headerColumn")}
                      onChange={eventHandlers.header}
                    ></kui-checkbox>
                  </SetterItem>
                </>
              )}
              {model.insertType == "formula" && (
                <SetterItem title={t("attr.property.formula")}>
                  <ExpressionInput
                    v-model={model.formulaString}
                    onChange={eventHandlers.formula}
                  ></ExpressionInput>
                </SetterItem>
              )}
              {model.insertType == "image" && (
                <>
                  <SetterItem title={t("attr.property.image")}>
                    <kui-button type="null" size="small" onClick={eventHandlers.image}>
                      {t("menu.dialog.insertImage")}
                    </kui-button>
                  </SetterItem>
                  <InsertImage
                    v-model={state.insertImageVis}
                    accessor={context.univer.__getInjector()}
                  />
                </>
              )}
              {model.insertType == "slashHeader" && (
                <SetterItem title={t("attr.property.slashHeaderData")}>
                  <InputSetter
                    v-model={model.text}
                    onChange={eventHandlers.slashText}
                  ></InputSetter>
                </SetterItem>
              )}
              {model.insertType == "slashHeader" && (
                <SetterItem title={t("attr.property.slashHeaderOrient")}>
                  <kui-radio-group
                    v-model={model.orientation}
                    size="small"
                    options={[
                      {
                        label: t("attr.property.topLeft"),
                        value: "tl",
                      },
                      {
                        label: t("attr.property.rightBottom"),
                        value: "rb",
                      },
                    ]}
                    onChange={eventHandlers.slashOrient}
                  ></kui-radio-group>
                </SetterItem>
              )}
              {model.insertType == "slashHeader" && (
                <SetterItem title={t("attr.property.fontFile")}>
                  <SelectSetter
                    v-model={model.lightFont}
                    labelKey="name"
                    valueKey="value"
                    options={fontList.value}
                    onSelectChange={eventHandlers.slashFontFile}
                    clearable
                  />
                </SetterItem>
              )}
              {model.insertType == "slashHeader" && (
                <SetterItem title={t("attr.property.boldFontFile")}>
                  <SelectSetter
                    v-model={model.boldFont}
                    labelKey="name"
                    valueKey="value"
                    options={fontList.value}
                    onSelectChange={eventHandlers.slashBoldFontFile}
                    clearable
                  />
                </SetterItem>
              )}
              {model.insertType == "slashHeader" && (
                <SetterItem>
                  <kui-button size="small" onClick={eventHandlers.refreshSlashHeader}>
                    {t("attr.property.refreshSlashHeader")}
                  </kui-button>
                </SetterItem>
              )}

              {model.insertType === "dataColumn" && (
                <SetterItem title={t("attr.property.dataSubject")}>
                  <SelectSetter
                    v-model={model.subjectId}
                    labelKey="subjectName"
                    valueKey="id"
                    placeholder={t("attr.property.dsPlaceholder")}
                    options={dataSubjectList.value}
                    onSelectChange={eventHandlers.subjectId}
                  />
                </SetterItem>
              )}

              {model.insertType === "dataColumn" && (
                <SetterItem title={t("attr.property.dataColumn")}>
                  <SelectSetter
                    v-model={model.fieldId}
                    labelKey="fieldName"
                    valueKey="id"
                    placeholder={t("attr.property.dcPlaceholder")}
                    options={state.fieldList}
                    filterable
                    onSelectChange={eventHandlers.fieldId}
                  />
                </SetterItem>
              )}

              {model.insertType === "dataColumn" && (
                <SetterItem title={t("attr.property.dataSetting")}>
                  <SelectSetter
                    v-model={model.dataSetting}
                    options={
                      state.type == "group"
                        ? DATA_SETTING_OPTIONS
                        : DATA_SETTING_OPTIONS.slice(0, 1)
                    }
                    onSelectChange={eventHandlers.dataSetting}
                  />
                </SetterItem>
              )}

              {model.insertType === "dataColumn" && model.dataSetting === "group" && (
                <SetterItem title={t("attr.property.groupType")}>
                  <SelectSetter
                    v-model={model.groupType}
                    options={GROUP_TYPE_OPTIONS}
                    onSelectChange={eventHandlers.groupType}
                  />
                </SetterItem>
              )}

              {model.insertType === "dataColumn" && model.dataSetting === "summary" && (
                <SetterItem title={t("attr.property.summaryType")}>
                  <SelectSetter
                    v-model={model.summaryType}
                    options={SUMMARY_TYPE_OPTIONS}
                    onSelectChange={eventHandlers.summaryType}
                  />
                </SetterItem>
              )}
              {showFormat.value && (
                <>
                  <SetterItem title={t("attr.property.formatter")}>
                    <kui-select
                      v-model={model.formatter.preset}
                      onSelectChange={eventHandlers.formatChange}
                      onClear={eventHandlers.formatClear}
                      size="small"
                      clearable
                    >
                      {PRESET_FORMATTER.map((item) => {
                        if (item.options) {
                          return (
                            <kui-option-group label={item.label}>
                              {item.options.map((f) => {
                                return (
                                  <kui-option
                                    key={f.preset}
                                    label={f.label}
                                    value={f.preset}
                                  ></kui-option>
                                );
                              })}
                            </kui-option-group>
                          );
                        }
                      })}
                      <kui-option label="1"></kui-option>
                      <div class="more-format" onClick={() => (state.formatVis = true)}>
                        {t("attr.property.moreFormatter")}
                      </div>
                    </kui-select>
                  </SetterItem>
                  <FormatPanel
                    v-model={state.formatVis}
                    formatter={state.model.formatter}
                    onSave={eventHandlers.saveFormatter}
                  ></FormatPanel>
                </>
              )}
              <SetterItem title={t("attr.property.setTip")}>
                <InputSetter v-model={model.tips} onChange={eventHandlers.tipChange} />
              </SetterItem>
            </div>
          ) : (
            <>
              <div>{t("attr.property.tips")}</div>
              {model.insertType == "text" && (
                <SetterItem>
                  <kui-checkbox
                    v-model={model.header}
                    label={t("attr.property.headerColumn")}
                    onChange={eventHandlers.header}
                  ></kui-checkbox>
                </SetterItem>
              )}
              {showFormat.value && (
                <>
                  <SetterItem title={t("attr.property.formatter")}>
                    <kui-select
                      v-model={model.formatter.preset}
                      onSelectChange={eventHandlers.formatChange}
                      onClear={eventHandlers.formatClear}
                      size="small"
                      clearable
                    >
                      {PRESET_FORMATTER.map((item) => {
                        if (item.options) {
                          return (
                            <kui-option-group label={item.label}>
                              {item.options.map((f) => {
                                return (
                                  <kui-option
                                    key={f.preset}
                                    label={f.label}
                                    value={f.preset}
                                  ></kui-option>
                                );
                              })}
                            </kui-option-group>
                          );
                        }
                      })}
                      <kui-option label="1"></kui-option>
                      <div class="more-format" onClick={() => (state.formatVis = true)}>
                        {t("attr.property.moreFormatter")}
                      </div>
                    </kui-select>
                  </SetterItem>
                  <FormatPanel
                    v-model={state.formatVis}
                    formatter={state.model.formatter}
                    onSave={eventHandlers.saveFormatter}
                  ></FormatPanel>
                </>
              )}
            </>
          )}
        </kui-collapse>
      );
    };
  },
});
