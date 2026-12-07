import { defineComponent, reactive } from "vue";
import "./index.scss";
import { Smile } from "@szkingdom.koca/icons-vue";
import { useFunctionType } from "../hooks/useFunctionType";
import { useFunctions } from "../hooks/useFunctions";
import { useContextParam } from "../hooks/useContext";
import { useSysParams } from "../../../hooks/param";
import { useReportParam } from "../../../hooks/useReportParam";
import { useUniver } from "/@/projects/report-spreadsheet/hooks";
import TreeBox from "./tree-box";
import { IDescriptionService } from "@univerjs/sheets-formula";
import FunctionParams from "./function-params";
import FunctionHelp from "./function-help";
import { useExpression } from "../expression";
import { useDataSubject } from "../hooks/useDataSubject";
import { queryDataSubjectFieldList } from "../../../apis";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "OptionTree",
  props: ["filterStr"],
  emits: ["dbClick"],
  setup(props, { emit }) {
    const state = reactive<any>({
      type: "",
      info: null,
    });
    const { t } = useI18n();

    const univer = useUniver();
    const expression = useExpression();

    const functionType = useFunctionType();
    const functions = useFunctions();
    const { contextParam } = useContextParam(expression);
    const { sysParamList } = useSysParams();
    const { reportParamList } = useReportParam(univer);
    const { dataSubject } = useDataSubject(univer.value, expression);

    const varTree = computed(() => {
      return expression?.dataSubject
        ? []
        : [
            {
              code: "context",
              name: t("expression.context"),
              children: contextParam.value,
              disabled: true,
            },
            {
              code: "report",
              name: t("expression.report"),
              children: reportParamList.value,
              disabled: true,
            },
            {
              code: "system",
              name: t("expression.system"),
              children: sysParamList.value,
              disabled: true,
            },
          ];
    });

    const loadTree = async (node, resolve) => {
      switch (node.level) {
        case 0:
          nextTick(() => {
            resolve([
              {
                code: "context",
                name: t("expression.context"),
                disabled: true,
              },
              {
                code: "report",
                name: t("expression.report"),
                disabled: true,
              },
              {
                code: "system",
                name: t("expression.system"),
                disabled: true,
              },
              {
                name: t("expression.dataSubject"),
                code: "dataSubject",
                disabled: true,
              },
            ]);
          });
          break;
        case 1:
          if (node.data.code == "context") {
            resolve(contextParam.value);
          } else if (node.data.code == "report") {
            resolve(reportParamList.value);
          } else if (node.data.code == "system") {
            resolve(sysParamList.value);
          } else {
            resolve(dataSubject.value);
          }
          break;
        case 2:
          const { data } = await queryDataSubjectFieldList({ id: node.data.code });
          resolve(
            data.map((item) => {
              return {
                ...item,
                name: item.fieldName,
                code: `\$\$\$${node.data.code}.${item.id}`,
                leaf: true,
              };
            }),
          );
      }
    };
    const renderDesc = () => {
      const { type, info: functionInfo } = state;
      if (type == "function") {
        return (
          <div class="formula-select-function-content">
            <FunctionParams title={functionInfo.functionName} value={functionInfo.description} />

            <FunctionParams title={t("expression.grammar")}>
              <FunctionHelp
                prefix={functionInfo.functionName}
                value={functionInfo.functionParameter}
              />
            </FunctionParams>

            <FunctionParams
              title={t("expression.demo")}
              value={`${functionInfo.functionName}(${functionInfo.functionParameter
                .map((item) => item.example)
                .join(",")})`}
            />

            {functionInfo.functionParameter &&
              functionInfo.functionParameter.map((item) => (
                <FunctionParams
                  key={item.name}
                  title={item.name}
                  value={`${item.require ? t("expression.required") : t("expression.optional")} ${item.detail}`}
                />
              ))}
          </div>
        );
      } else {
        return (
          <FunctionParams
            title={functionInfo.code}
            value={functionInfo.description || functionInfo.name}
          />
        );
      }
    };

    const funcClick = (node) => {
      const injector = univer.value.__getInjector();
      const descriptionService = injector.get(IDescriptionService);
      const functionInfo = descriptionService.getFunctionInfo(node.code);
      state.type = "function";
      state.info = functionInfo;
    };

    const varClick = (node) => {
      state.type = "variable";
      state.info = node;
    };

    const handleDbClick = (data) => {
      emit("dbClick", data.code);
    };

    return () => {
      return (
        <div class="option-tree">
          <TreeBox
            class="tree-box-item"
            title={t("expression.functionType")}
            data={functionType}
          ></TreeBox>
          <TreeBox
            class="tree-box-item"
            title={t("expression.function")}
            data={functions}
            onNodeClick={funcClick}
            onDbClick={handleDbClick}
          ></TreeBox>
          <TreeBox
            class="tree-box-item"
            title={t("expression.var")}
            data={varTree.value}
            lazy={expression?.dataSubject}
            load={loadTree}
            onNodeClick={varClick}
            onDbClick={handleDbClick}
          ></TreeBox>
          <div class="description">
            {state.info ? (
              <div class="content">{renderDesc()}</div>
            ) : (
              <div class="empty-place">
                <kui-icon>
                  <Smile />
                </kui-icon>
                <span>{t("expression.noSelect")}</span>
              </div>
            )}
          </div>
        </div>
      );
    };
  },
});
