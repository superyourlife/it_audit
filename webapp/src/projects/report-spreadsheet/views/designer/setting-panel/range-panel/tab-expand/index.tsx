import { defineComponent } from "vue";
import {
  SelectSetter,
  SetterItem,
  RadioGroupSetter,
  RangeSelectSetter,
} from "../../setters";
import SvgIcon from "/@/projects/report-spreadsheet/components/svg-icon";
import { SelectionType, useSettingContext } from "../../context";
import { getCell, setCellCustomMetadata } from "../../../utils/cell";
import { getCommandTarget } from "../../../sheet/utils";
// 保留原有模块初始化和样式副作用。
import "../../../apis";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { cloneDeep } from "lodash-es";
import { useListener } from "../../../hooks/useListener";

export default defineComponent({
  name: "TabExpand",
  setup(porps, { expose }) {
    const context = useSettingContext();
    const { t } = useI18n();
    const state = reactive<any>({
      model: {},
      sort: [],
      dataSubject: [],
      activePane: ["sort"],
    });

    const EXPAND_DIRECTION_OPTIONS = [
      { label: t("attr.expand.none"), value: "", iconName: "none" },
      { label: t("attr.expand.vertical"), value: "v", iconName: "vertical" },
      { label: t("attr.expand.horizontal"), value: "h", iconName: "horizontal" },
    ];

    const PARENT_CELL_TYPE_OPTIONS = [
      { label: t("attr.expand.none"), value: "none" },
      { label: t("attr.expand.default"), value: "default" },
      { label: t("attr.expand.custom"), value: "custom" },
    ];

    const eventHandlers = {
      expandDirection(val) {
        setCellCustomMetadata(context, { ...state.model, expand: val });
      },
      leftParentType(val) {
        if (val === "custom" && state.model.leftParentCell === undefined) {
          state.model.leftParentCell = "A1";
        }
        setCellCustomMetadata(context, state.model);
      },
      leftParentCell(val) {
        setCellCustomMetadata(context, state.model);
      },
      topParentType(val) {
        if (val === "custom" && state.model.topParentCell === undefined) {
          state.model.topParentCell = "A1";
        }
        setCellCustomMetadata(context, state.model);
      },
      topParentCell(val) {
        setCellCustomMetadata(context, state.model);
      },
    };

    const init = () => {
      if (context.selections && context.selectionsInfo?.type == SelectionType.CELL) {
        const cell = getCell(context);
        const custom = cell?.custom;
        state.model = cloneDeep(custom) || {};
        if (state.model.leftParentType === undefined) {
          state.model.leftParentType = "default";
        }
        if (state.model.topParentType === undefined) {
          state.model.topParentType = "default";
        }
        state.sort = custom?.sort || [];
      }
    };

    const initDataSubject = () => {
      const injector = context.univer.__getInjector();
      const target = getCommandTarget(injector);
      if (!target) return;
      const workbookCustom = target.workbook.getCustomMetadata();
      state.dataSubject = (workbookCustom?.dataSubject || []).map((item) => {
        return {
          code: item.id,
          name: item.subjectName,
        };
      });
    };

    useListener(context.univerAPI, init);

    watch(() => context.selections, init);

    onMounted(() => {
      if (context.selections.length > 0) {
        init();
      }
      initDataSubject();
    });

    expose({
      init,
    });


    return () => {
      const { model, sort } = state;
      return (
        <kui-collapse class="tab-expand" v-model={state.activePane}>
          <SetterItem title={t("attr.expand.orientation")}>
            <RadioGroupSetter
              v-model={model.expand}
              options={EXPAND_DIRECTION_OPTIONS}
              onChange={eventHandlers.expandDirection}
            >
              {{
                label(item) {
                  return (
                    <div style="display: flex; align-items: center; gap: 4px">
                      <SvgIcon name={item.iconName} />
                      {item.label}
                    </div>
                  );
                },
              }}
            </RadioGroupSetter>
          </SetterItem>

          <SetterItem title={t("attr.expand.leftParent")}>
            <SelectSetter
              v-model={model.leftParentType}
              options={PARENT_CELL_TYPE_OPTIONS}
              onSelectChange={eventHandlers.leftParentType}
            />
            {model.leftParentType === "custom" && (
              <RangeSelectSetter
                v-model={model.leftParentCell}
                onChange={eventHandlers.leftParentCell}
                style="margin-top: 10px"
              />
            )}
          </SetterItem>

          <SetterItem title={t("attr.expand.topParent")}>
            <SelectSetter
              v-model={model.topParentType}
              options={PARENT_CELL_TYPE_OPTIONS}
              onSelectChange={eventHandlers.topParentType}
            />
            {model.topParentType === "custom" && (
              <RangeSelectSetter
                v-model={model.topParentCell}
                onChange={eventHandlers.topParentCell}
                style="margin-top: 10px"
              />
            )}
          </SetterItem>
          {/* <SetterGroup title="扩展后排序" name="sort">
            <SortSetter sort={sort} load={loadTree} onChange={handleChange} />
          </SetterGroup> */}
        </kui-collapse>
      );
    };
  },
});
