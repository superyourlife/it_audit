import { defineComponent } from "vue";
import { SelectSetter, SetterItem, SetterGroup, InputSetter } from "../../setters";
import { SelectionType, useSettingContext } from "../../context";
import { getCell, getWorksheet, setCellCustomMetadata } from "../../../utils/cell";
import { queryDataSubjectFieldList, queryDictList } from "../../../apis";
import { ElMessage, ElMessageBox } from "element-plus";
import { Plus } from "@szkingdom.koca/icons-vue";
import { uid } from "../../../utils/uid";
import { VueDraggableNext } from "vue-draggable-next";
import HyperlinkItem from "./hyperlink-item";
import { cloneDeep } from "lodash-es";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { useReportParam } from "../../../hooks/useReportParam";
import HyperlinkEdit from "./hyperlink-edit";
import ConditionEdit from "./condition-edit";
import { ICommandService } from "@univerjs/core";
import { CustomPagiOperation } from "../../../sheet/plugins/toolsReLayout/commands/customPagi";
import { useListener } from "../../../hooks/useListener";

export default defineComponent({
  name: "TabAdvanced",
  setup() {
    const context = useSettingContext();
    const { t } = useI18n();
    const { reportParamList } = useReportParam({ value: context.univer });
    provide("reportParam", reportParamList);
    const init = async () => {
      const { startRow, startColumn } = context.selections[0];
      const { worksheet, workbook } = getWorksheet(context);
      const rowManager = worksheet.getRowManager();
      const rowCustom = rowManager.getCustomMetadata(startRow);
      state.rowPagiBefore = !!rowCustom?.rowPagiBefore;
      state.rowPagiAfter = !!rowCustom?.rowPagiAfter;
      const colManager = worksheet.getColumnManager();
      const colCustom = colManager.getCustomMetadata(startColumn);
      state.colPagiBefore = !!colCustom?.colPagiBefore;
      state.colPagiAfter = !!colCustom?.colPagiAfter;

      const cell = getCell(context);
      const cellCustom = cell?.custom;
      if (cellCustom?.dataTransfer) {
        state.dataTransfer = cellCustom.dataTransfer;
        if (state.dataTransfer.dictType == "dataSubject" && state.dataTransfer.sid) {
          const { data } = await queryDataSubjectFieldList({ id: state.dataTransfer.sid });
          state.fieldList = data;
        }
      } else {
        state.dataTransfer = {
          type: "dict",
        };
      }

      // 初始化超链接
      if (cellCustom?.hyperlink?.length > 0) {
        state.hyperlink = cellCustom.hyperlink;
      } else {
        state.hyperlink = [];
      }

      // 初始化条件
      if (cellCustom?.condition?.length > 0) {
        state.condition = cellCustom.condition;
      } else {
        state.condition = [];
      }

      //初始化数据主题
      const book = workbook.getCustomMetadata();
      state.dataSubject = book?.dataSubject || [];
    };
    useListener(context.univerAPI, init);
    watch(() => context.selections, init);
    onMounted(async () => {
      if (context.selections) {
        init();
      }
      const { data } = await queryDictList();
      state.dictList = data;
    });

    const active = ref(["page", "hyperlink", "condition", "transfer"]);
    const state = reactive<any>({
      rowPagiBefore: false,
      rowPagiAfter: false,
      colPagiBefore: false,
      colPagiAfter: false,
      dataTransfer: {
        type: "dict",
      },
      dictList: [],
      dataSubject: [],
      fieldList: [],
      editDataVis: false,
      editData: "",
      hyperlink: [],
      linkEdit: {
        visible: false,
        data: null,
      },
      condition: [],
      conditionEdit: {
        visible: false,
        data: null,
      },
    });

    const setPagiCustom = (val, prop) => {
      const injector = context.univer.__getInjector();
      const range = context.selections[0];
      const commandService = injector.get(ICommandService);
      commandService.syncExecuteCommand(CustomPagiOperation.id, {
        range,
        prop,
        value: val,
      });
    };

    const eventHandlers = {
      rb(val) {
        setPagiCustom(val, "rowPagiBefore");
      },
      ra(val) {
        setPagiCustom(val, "rowPagiAfter");
      },
      cb(val) {
        setPagiCustom(val, "colPagiBefore");
      },
      ca(val) {
        setPagiCustom(val, "colPagiAfter");
      },
      dictTypeChange(val) {
        state.dataTransfer = {
          type: "dict",
          dictType: val,
          expr: state.dataTransfer.expr,
          labelKey: val == "systemDict" ? "dictItemName" : val == "custom" ? "label" : "",
          valueKey: val == "systemDict" ? "dictItemCode" : val == "custom" ? "value" : "",
        };
        eventHandlers.commonChange(val, "dictType");
      },
      commonChange(val, prop) {
        setCellCustomMetadata(context, {
          dataTransfer: {
            ...state.dataTransfer,
            [prop]: val,
          },
        });
      },

      async subjectChange(val) {
        const { data } = await queryDataSubjectFieldList({ id: val });
        state.fieldList = data;
        eventHandlers.commonChange(val, "sid");
      },
      saveData() {
        try {
          state.dataTransfer.data = JSON.parse(state.editData);
          state.editDataVis = false;
          eventHandlers.commonChange(state.dataTransfer.data, "data");
        } catch (e) {
          ElMessage.error(t("attr.advance.error"));
        }
      },
    };

    const dictType = [
      {
        label: t("attr.advance.systemDict"),
        value: "systemDict",
      },
      {
        label: t("attr.advance.dataSubject"),
        value: "dataSubject",
      },
      {
        label: t("attr.advance.custom"),
        value: "custom",
      },
    ];

    const items = [
      { label: t("attr.advance.url"), value: "url" },
      { label: t("attr.advance.router"), value: "router" },
      { label: t("attr.advance.function"), value: "function" },
    ];

    const handleCommand = (command) => {
      state.hyperlink.push({
        hi: uid(6),
        type: command,
        label: getLinkLabel(command),
        args: [],
      });
      const extra: any = {};
      if (state.hyperlink.length == 1) {
        extra.s = {
          cl: {
            rgb: "#0066ff",
          },
          ul: {
            s: 1,
          },
        };
      }
      setCellCustomMetadata(
        context,
        {
          hyperlink: state.hyperlink,
        },
        extra,
      );
    };

    const getLinkLabel = (command) => {
      let prefix = "";
      switch (command) {
        case "url":
          prefix = t("attr.advance.url");
          break;
        case "router":
          prefix = t("attr.advance.router");
          break;
        case "function":
          prefix = t("attr.advance.function");
      }
      const links = state.hyperlink.filter((h) => h.type == command);
      let index = 1;
      let name = `${prefix}${index}`;
      while (links.find((l) => l.label == name)) {
        name = `${prefix}${++index}`;
      }
      return name;
    };

    const handleEdit = (link) => {
      link.oldMenuCode = link.menuCode;
      state.linkEdit.data = cloneDeep(link);
      state.linkEdit.visible = true;
    };

    const handleCopy = (link) => {
      const item = cloneDeep(link);
      state.hyperlink.push({
        ...item,
        hi: uid(6),
        label: ``,
      });
    };

    const handleRemove = (link) => {
      ElMessageBox.confirm(t("attr.advance.removeHyperlink"), t("attr.advance.tips"), {
        type: "warning",
      }).then(() => {
        const index = state.hyperlink.findIndex((h) => h.hi == link.hi);
        state.hyperlink.splice(index, 1);
        const extra: any = {};
        if (state.hyperlink.length == 0) {
          extra.s = {
            cl: {
              rgb: "",
            },
            ul: {
              s: 0,
            },
          };
        }
        setCellCustomMetadata(context, { hyperlink: state.hyperlink }, extra);
      });
    };

    const addCondition = (e) => {
      e.stopPropagation();
      e.preventDefault();
      state.condition.push({
        ci: uid(6),
        label: t("attr.condition.label") + (state.condition.length + 1),
        rule: {
          type: "expr",
          expr: "",
        },
        style: {},
        scope: "cell",
        hideLink: [],
      });
      setCellCustomMetadata(context, {
        condition: state.condition,
      });
    };

    const handleRuleEdit = (rule) => {
      state.conditionEdit.data = cloneDeep(rule);
      state.conditionEdit.visible = true;
    };
    const handleRuleCopy = (rule) => {
      const item = cloneDeep(rule);
      state.condition.push({
        ...item,
        ci: uid(6),
        label: `${t("attr.condition.label")}${state.condition.length + 1}`,
      });
    };
    const handleRuleRemove = (rule) => {
      ElMessageBox.confirm(t("attr.condition.remove.confirm"), t("attr.condition.remove.tips"), {
        type: "warning",
      }).then(() => {
        const index = state.condition.findIndex((c) => c.ci == rule.ci);
        state.condition.splice(index, 1);
        setCellCustomMetadata(context, { condition: state.condition });
      });
    };

    const saveLink = () => {
      const index = state.hyperlink.findIndex((link) => link.hi == state.linkEdit.data.hi);
      state.hyperlink[index] = state.linkEdit.data;
      setCellCustomMetadata(context, {
        hyperlink: state.hyperlink,
      });
      state.linkEdit.visible = false;
    };

    const saveCondition = () => {
      const index = state.condition.findIndex((link) => link.ci == state.conditionEdit.data.ci);
      state.condition[index] = state.conditionEdit.data;
      setCellCustomMetadata(context, {
        condition: state.condition,
      });
      state.conditionEdit.visible = false;
    };

    return () => {
      return context.selectionsInfo?.type == SelectionType.CELL ? (
        <kui-collapse v-model={active.value} class="tab-advanced">
          <SetterGroup title={t("attr.advance.pagi")} name="page">
            <kui-checkbox
              v-model={state.rowPagiBefore}
              label={t("attr.advance.rowBefore")}
              onChange={eventHandlers.rb}
            ></kui-checkbox>
            <kui-checkbox
              v-model={state.rowPagiAfter}
              label={t("attr.advance.rowAfter")}
              onChange={eventHandlers.ra}
            ></kui-checkbox>
            <kui-checkbox
              v-model={state.colPagiBefore}
              label={t("attr.advance.colBefore")}
              onChange={eventHandlers.cb}
            ></kui-checkbox>
            <kui-checkbox
              v-model={state.colPagiAfter}
              label={t("attr.advance.colAfter")}
              onChange={eventHandlers.ca}
            ></kui-checkbox>
          </SetterGroup>
          <SetterGroup
            name="hyperlink"
            v-slots={{
              title() {
                return (
                  <kui-dropdown items={items} onCommand={handleCommand} size="small">
                    <span
                      style="display: flex;align-items: center"
                      onClick={(e) => {
                        e.preventDefault();
                        e.stopPropagation();
                      }}
                    >
                      {t("attr.advance.hyperlink")}
                      <kui-icon size={12} style="margin-left:4px;">
                        <Plus />
                      </kui-icon>
                    </span>
                  </kui-dropdown>
                );
              },
              default() {
                return (
                  <VueDraggableNext list={state.hyperlink} class="list">
                    {state.hyperlink.map((link) => {
                      return (
                        <HyperlinkItem
                          item={link}
                          key={link.hi}
                          onEdit={() => handleEdit(link)}
                          onCopy={() => handleCopy(link)}
                          onRemove={() => handleRemove(link)}
                        ></HyperlinkItem>
                      );
                    })}
                  </VueDraggableNext>
                );
              },
            }}
          ></SetterGroup>
          <SetterGroup
            name="condition"
            v-slots={{
              title() {
                return (
                  <div>
                    <span
                      style="display: flex;align-items: center"
                      onClick={(e) => {
                        e.preventDefault();
                        e.stopPropagation();
                      }}
                    >
                      {t("attr.advance.condition")}
                      <kui-icon onClick={addCondition} size={12} style="margin-left:4px;">
                        <Plus />
                      </kui-icon>
                    </span>
                  </div>
                );
              },
              default() {
                return (
                  <VueDraggableNext list={state.condition} class="list">
                    {state.condition.map((con) => {
                      return (
                        <HyperlinkItem
                          item={con}
                          key={con.ci}
                          onEdit={() => handleRuleEdit(con)}
                          onCopy={() => handleRuleCopy(con)}
                          onRemove={() => handleRuleRemove(con)}
                        ></HyperlinkItem>
                      );
                    })}
                  </VueDraggableNext>
                );
              },
            }}
          ></SetterGroup>
          <SetterGroup title={t("attr.advance.dataTransfer")} name="transfer">
            <SetterItem title={t("attr.advance.transType")}>
              <SelectSetter
                v-model={state.dataTransfer.type}
                options={[{ label: t("attr.advance.dict"), value: "dict" }]}
              />
            </SetterItem>
            <SetterItem title={t("attr.advance.dictType")}>
              <SelectSetter
                v-model={state.dataTransfer.dictType}
                options={dictType}
                clearable
                onSelectChange={eventHandlers.dictTypeChange}
              />
            </SetterItem>
            {state.dataTransfer.dictType == "systemDict" && (
              <SetterItem title={t("attr.advance.dictItem")}>
                <SelectSetter
                  v-model={state.dataTransfer.dictCode}
                  options={state.dictList}
                  labelKey="dictName"
                  valueKey="dictCode"
                  filterable
                  onSelectChange={(val) => eventHandlers.commonChange(val, "dictCode")}
                />
              </SetterItem>
            )}
            {state.dataTransfer.dictType == "dataSubject" && [
              <SetterItem title={t("attr.advance.dataSubject")}>
                <SelectSetter
                  v-model={state.dataTransfer.sid}
                  options={state.dataSubject}
                  labelKey="subjectName"
                  valueKey="id"
                  onSelectChange={eventHandlers.subjectChange}
                ></SelectSetter>
              </SetterItem>,
              <SetterItem title={t("attr.advance.valueKey")}>
                <SelectSetter
                  v-model={state.dataTransfer.valueKey}
                  options={state.fieldList}
                  labelKey="fieldName"
                  valueKey="id"
                  onSelectChange={(val) => eventHandlers.commonChange(val, "valueKey")}
                ></SelectSetter>
              </SetterItem>,
              <SetterItem title={t("attr.advance.labelKey")}>
                <SelectSetter
                  v-model={state.dataTransfer.labelKey}
                  options={state.fieldList}
                  labelKey="fieldName"
                  valueKey="id"
                  onSelectChange={(val) => eventHandlers.commonChange(val, "labelKey")}
                ></SelectSetter>
              </SetterItem>,
            ]}
            {state.dataTransfer.dictType == "custom" && [
              <SetterItem title={t("attr.advance.customData")}>
                <kui-button
                  text
                  onClick={() => {
                    state.editData = JSON.stringify(state.dataTransfer.data || []);
                    state.editDataVis = true;
                  }}
                >
                  编辑数据
                </kui-button>
              </SetterItem>,
              <SetterItem title={t("attr.advance.valueKey")}>
                <InputSetter
                  v-model={state.dataTransfer.valueKey}
                  onChange={(val) => eventHandlers.commonChange(val, "valueKey")}
                ></InputSetter>
              </SetterItem>,
              <SetterItem title={t("attr.advance.labelKey")}>
                <InputSetter
                  v-model={state.dataTransfer.labelKey}
                  onChange={(val) => eventHandlers.commonChange(val, "labelKey")}
                ></InputSetter>
              </SetterItem>,
              <kui-dialog
                title={t("attr.advance.editData")}
                v-model={state.editDataVis}
                width="800"
                height="640px"
                ok-callback={eventHandlers.saveData}
              >
                <kui-json-editor
                  v-model={state.editData}
                  type="json"
                  height="500px"
                  width="100%"
                ></kui-json-editor>
              </kui-dialog>,
            ]}
            <SetterItem title={t("attr.advance.expr")}>
              <InputSetter
                v-model={state.dataTransfer.expr}
                tips={t("attr.advance.exprTips")}
                onChange={(val) => eventHandlers.commonChange(val, "expr")}
                style="width:calc(100% - 20px);"
              ></InputSetter>
            </SetterItem>
          </SetterGroup>
          <HyperlinkEdit
            v-model={state.linkEdit.visible}
            data={state.linkEdit.data}
            onSave={saveLink}
          />
          <ConditionEdit
            v-model={state.conditionEdit.visible}
            data={state.conditionEdit.data}
            hyperlink={state.hyperlink}
            onSave={saveCondition}
          />
        </kui-collapse>
      ) : (
        <div>{t("attr.property.tips")}</div>
      );
    };
  },
});
