import { defineComponent } from "vue";
import {
  SelectSetter,
  SetterItem,
  SetterGroup,
  FontBaseSetter,
  FontFormatSetter,
  BorderTypeSetter,
  ColorPickerSetter,
  TextAlignHorizontalSetter,
  TextAlignVerticalSetter,
  TextRotationSetter,
  RadioGroupSetter,
} from "../../setters";
import SvgIcon from "/@/projects/report-spreadsheet/components/svg-icon";
import { useSettingContext } from "../../context";
import { ICommandService, BorderStyleTypes, WrapStrategy, BaselineOffset } from "@univerjs/core";
import {
  SetRangeFontFamilyCommand,
  SetRangeFontSizeCommand,
  SetRangeBoldCommand,
  SetRangeItalicCommand,
  SetRangeUnderlineCommand,
  SetRangeStrickThroughCommand,
  SetRangeTextColorCommand,
  SetRangeSubscriptCommand,
  SetRangeSuperscriptCommand,
} from "@univerjs/sheets-ui";
import {
  SetBorderBasicCommand,
  SetHorizontalTextAlignCommand,
  SetVerticalTextAlignCommand,
  SetTextWrapCommand,
  SetTextRotationCommand,
} from "@univerjs/sheets";
import { getCommandTarget } from "../../../sheet/utils";
import { IStyleData } from "@univerjs/presets";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { presetThemes } from "../../../sheet/theme";
import "./index.scss";
import ThemeBlock from "./theme-block";
import { ThemeCellBlockOperation } from "../../../sheet/plugins/toolsReLayout/commands/themesetting";

export default defineComponent({
  name: "TabStyle",
  setup() {
    const { t } = useI18n();
    const context = useSettingContext();
    const model = ref<Record<string, any>>({});
    const state = reactive({
      styleSetting: "custom",
      block: "",
      themeName: "",
    });
    const activeCollapses = ref(["text", "cell", "align"]);

    const normalizeModel = (styleData: IStyleData = {}) => {
      const { ff, fs, bl, it, ul, st, cl, va, ht, vt, tb, tr } = styleData;

      return {
        fontBase: {
          ff: ff ?? "Arial",
          fs: fs ?? "11",
        },
        fontFormat: {
          bl,
          it,
          ul,
          st,
          cl,
          va,
        },
        borderColor: model.value.borderColor || "rgb(0,0,0)",
        borderType: model.value.borderType || "all",
        borderStyle: model.value.borderStyle || BorderStyleTypes.THIN,
        textAlignHorizontal: ht,
        textAlignVertical: vt,
        textWrap: tb,
        textRotation: tr?.v === 1 ? 90 : tr?.a || 0,
      };
    };

    const BORDER_STYLE_OPTIONS = [
      {
        label: "",
        value: BorderStyleTypes.THIN,
      },
      {
        label: " ",
        value: BorderStyleTypes.HAIR,
      },
      {
        label: BorderStyleTypes.DOTTED,
        value: BorderStyleTypes.DOTTED,
      },
      {
        label: BorderStyleTypes.DASHED,
        value: BorderStyleTypes.DASHED,
      },
      {
        label: BorderStyleTypes.DASH_DOT,
        value: BorderStyleTypes.DASH_DOT,
      },
      {
        label: BorderStyleTypes.DASH_DOT_DOT,
        value: BorderStyleTypes.DASH_DOT_DOT,
      },
      {
        label: BorderStyleTypes.MEDIUM,
        value: BorderStyleTypes.MEDIUM,
      },
      {
        label: BorderStyleTypes.MEDIUM_DASHED,
        value: BorderStyleTypes.MEDIUM_DASHED,
      },
      {
        label: BorderStyleTypes.MEDIUM_DASH_DOT,
        value: BorderStyleTypes.MEDIUM_DASH_DOT,
      },
      {
        label: BorderStyleTypes.MEDIUM_DASH_DOT_DOT,
        value: BorderStyleTypes.MEDIUM_DASH_DOT_DOT,
      },
      {
        label: BorderStyleTypes.THICK,
        value: BorderStyleTypes.THICK,
      },
    ];

    const BORDER_STYLE_ICON_MAP = {
      [BorderStyleTypes.DASH_DOT]: "border-dash-dot",
      [BorderStyleTypes.DASH_DOT_DOT]: "border-dash-dot-dot",
      [BorderStyleTypes.DASHED]: "border-dashed",
      [BorderStyleTypes.HAIR]: "border-hair",
      [BorderStyleTypes.MEDIUM]: "border-medium",
      [BorderStyleTypes.MEDIUM_DASH_DOT]: "border-medium-dash-dot",
      [BorderStyleTypes.MEDIUM_DASH_DOT_DOT]: "border-medium-dash-dot-dot",
      [BorderStyleTypes.MEDIUM_DASHED]: "border-medium-dashed",
      [BorderStyleTypes.THICK]: "border-thick",
      [BorderStyleTypes.THIN]: "border-thin",
    };

    const TEXT_WRAP_OPTIONS = computed(() => {
      return [
        {
          label: t("menu.textWrap.overflow"),
          icon: "overflow-single",
          value: WrapStrategy.OVERFLOW,
        },
        {
          label: t("menu.textWrap.wrap"),
          icon: "autowrap-single",
          value: WrapStrategy.WRAP,
        },
        {
          label: t("menu.textWrap.clip"),
          icon: "truncation-single",
          value: WrapStrategy.CLIP,
        },
      ];
    });

    /**
     * 通用设置样式
     * @param setMethod 具体的设置样式的方法
     */
    const commonSetStyle = (setMethod) => {
      const injector = context.univer.__getInjector();

      // 前置检查
      const commandService = injector.get(ICommandService);
      const target = getCommandTarget(injector);
      if (!target) return;

      setMethod(commandService, target);
    };

    const eventHandlers = {
      fontBase: (key, val) => {
        if (key === "ff") {
          commonSetStyle((commandService) => {
            commandService.executeCommand(SetRangeFontFamilyCommand.id, {
              value: val,
            });
          });
        }
        if (key === "fs") {
          commonSetStyle((commandService) => {
            commandService.executeCommand(SetRangeFontSizeCommand.id, {
              value: val,
            });
          });
        }
      },
      fontFormat: (key, val) => {
        const commandsMap = {
          bl: SetRangeBoldCommand,
          it: SetRangeItalicCommand,
          ul: SetRangeUnderlineCommand,
          st: SetRangeStrickThroughCommand,
          cl: SetRangeTextColorCommand,
          va: {
            [BaselineOffset.SUPERSCRIPT]: SetRangeSuperscriptCommand,
            [BaselineOffset.SUBSCRIPT]: SetRangeSubscriptCommand,
          },
        };

        if (key === "cl") {
          commonSetStyle((commandService) => {
            commandService.executeCommand(commandsMap[key].id, {
              value: val.rgb,
            });
          });
        } else if (key === "va") {
          const [newOffset, oldOffset] = val;
          commonSetStyle((commandService) => {
            if (newOffset === BaselineOffset.NORMAL) {
              commandService.executeCommand(commandsMap[key][oldOffset].id);
            } else {
              commandService.executeCommand(commandsMap[key][newOffset].id);
            }
          });
        } else {
          commonSetStyle((commandService) => {
            commandService.executeCommand(commandsMap[key].id);
          });
        }
      },
      borderCommon: () => {
        let {
          borderType = "all",
          borderStyle = BorderStyleTypes.THIN,
          borderColor = "#466AF7",
        } = model.value;

        commonSetStyle((commandService, target) => {
          const { unitId, subUnitId } = target;

          commandService.executeCommand(SetBorderBasicCommand.id, {
            unitId,
            subUnitId,
            value: { type: borderType, color: borderColor, style: borderStyle },
          });
        });
      },
      textAlignHorizontal: (val) => {
        commonSetStyle((commandService) => {
          commandService.executeCommand(SetHorizontalTextAlignCommand.id, {
            value: val,
          });
        });
      },
      textAlignVertical: (val) => {
        commonSetStyle((commandService) => {
          commandService.executeCommand(SetVerticalTextAlignCommand.id, {
            value: val,
          });
        });
      },
      textWrap: (val) => {
        commonSetStyle((commandService) => {
          commandService.executeCommand(SetTextWrapCommand.id, {
            value: val,
          });
        });
      },
      textRotation: (val) => {
        commonSetStyle((commandService) => {
          commandService.executeCommand(SetTextRotationCommand.id, {
            value: val,
          });
        });
      },
    };

    const updateModel = () => {
      const sheet = context.univerAPI.getActiveWorkbook().getActiveSheet().getSheet();
      const workbook = context.univerAPI.getActiveWorkbook().getWorkbook();
      const { startRow, startColumn } = context.selections[0];
      const cellData = sheet.getCell(startRow, startColumn);
      const { custom } = cellData;
      if (custom?.theme) {
        state.styleSetting = "theme";
        state.block = custom.theme;
      } else {
        state.styleSetting = "custom";
        state.block = "";
        const styles = workbook.getStyles();

        if (cellData && styles) {
          const styleData = styles.getStyleByCell(cellData) ?? null;

          if (styleData) {
            model.value = normalizeModel(toRaw(styleData));
          } else {
            model.value = normalizeModel({});
          }
        }
      }

      const workbookCustom = workbook.getCustomMetadata();
      state.themeName = workbookCustom?.theme || t("attr.theme.kocaTable.name");
    };

    watch(() => context.selections, updateModel, { immediate: true });

    const styleOptions = [
      {
        label: t("attr.style.theme"),
        value: "theme",
      },
      {
        label: t("attr.style.custom"),
        value: "custom",
      },
    ];
    const selectBlock = (label) => {
      state.block = label;
      const theme = presetThemes.find((t) => t.themeName == state.themeName);
      const block = theme.block.find((b) => b.label == label);
      const injector = context.univer.__getInjector();
      const commandService = injector.get(ICommandService);
      commandService.executeCommand(ThemeCellBlockOperation.id, block);
    };

    const renderThemeBlockList = () => {
      const theme = presetThemes.find((t) => t.themeName == state.themeName);
      return theme.block.map((block) => {
        return <ThemeBlock block={block} selBlock={state.block} onSelect={selectBlock} />;
      });
    };

    const handleChange = (val) => {
      if (val == "custom") {
        const injector = context.univer.__getInjector();
        const commandService = injector.get(ICommandService);
        const result = commandService.executeCommand(ThemeCellBlockOperation.id, { label: "" });
        if (result) {
          updateModel();
        }
      }
    };

    return () => {
      return (
        <kui-collapse v-model={activeCollapses.value} class="tab-style">
          <SetterItem title={t("attr.style.setting")}>
            <RadioGroupSetter
              v-model={state.styleSetting}
              options={styleOptions}
              onChange={handleChange}
            />
          </SetterItem>
          {state.styleSetting == "custom" ? (
            <>
              <SetterGroup title={t("attr.style.text")} name="text">
                <SetterItem title={t("attr.style.font")}>
                  <FontBaseSetter
                    v-model={model.value.fontBase}
                    onChange={eventHandlers.fontBase}
                  />
                </SetterItem>
                <SetterItem title={t("attr.style.font")}>
                  <FontFormatSetter
                    v-model={model.value.fontFormat}
                    onChange={eventHandlers.fontFormat}
                  />
                </SetterItem>
              </SetterGroup>

              <SetterGroup title={t("attr.style.cell")} name="cell">
                <SetterItem title={t("attr.style.borderType")}>
                  <BorderTypeSetter
                    v-model={model.value.borderType}
                    onChange={eventHandlers.borderCommon}
                  />
                </SetterItem>
                <SetterItem title={t("attr.style.borderStyle")}>
                  <SelectSetter
                    v-model={model.value.borderStyle}
                    options={BORDER_STYLE_OPTIONS}
                    onSelectChange={eventHandlers.borderCommon}
                  >
                    {{
                      customOption(item) {
                        return (
                          <div style="display: flex; align-items: center; min-width: 100%; height: 100%;">
                            <SvgIcon name={BORDER_STYLE_ICON_MAP[item.value]} style="flex: 1" />
                          </div>
                        );
                      },
                      label() {
                        return (
                          <div style="display: flex; align-items: center; min-width: 100%; height: 100%;">
                            <SvgIcon
                              name={BORDER_STYLE_ICON_MAP[model.value.borderStyle]}
                              style="flex: 1"
                            />
                          </div>
                        );
                      },
                    }}
                  </SelectSetter>
                </SetterItem>
                <SetterItem title={t("attr.style.borderColor")}>
                  <ColorPickerSetter
                    v-model={model.value.borderColor}
                    onChange={eventHandlers.borderCommon}
                  />
                </SetterItem>
              </SetterGroup>

              <SetterGroup title={t("attr.style.align")} name="align">
                <SetterItem title={t("attr.style.horizontal")}>
                  <TextAlignHorizontalSetter
                    v-model={model.value.textAlignHorizontal}
                    onChange={eventHandlers.textAlignHorizontal}
                  />
                </SetterItem>
                <SetterItem title={t("attr.style.vertical")}>
                  <TextAlignVerticalSetter
                    v-model={model.value.textAlignVertical}
                    onChange={eventHandlers.textAlignVertical}
                  />
                </SetterItem>
                <SetterItem title={t("attr.style.wrap")}>
                  <SelectSetter
                    v-model={model.value.textWrap}
                    options={TEXT_WRAP_OPTIONS.value}
                    onChange={eventHandlers.textWrap}
                  >
                    {{
                      customOption(item) {
                        return (
                          <div style="display: flex; align-items: center; min-width: 100%; height: 100%;">
                            <SvgIcon name={item.icon} />
                            <span style="flex: 1; margin-left: 4px">{item.label}</span>
                          </div>
                        );
                      },
                      label() {
                        const item = TEXT_WRAP_OPTIONS.value.find(
                          (item) => item.value === model.value.textWrap,
                        );
                        return (
                          item && (
                            <div style="display: flex; align-items: center; min-width: 100%; height: 100%;">
                              <SvgIcon name={item.icon} />
                              <span style="flex: 1; margin-left: 4px">{item.label}</span>
                            </div>
                          )
                        );
                      },
                    }}
                  </SelectSetter>
                </SetterItem>

                <SetterItem title={t("attr.style.orientation")}>
                  <TextRotationSetter
                    v-model={model.value.textRotation}
                    onChange={eventHandlers.textRotation}
                  />
                </SetterItem>
              </SetterGroup>
            </>
          ) : (
            <div class="theme-block-list">{renderThemeBlockList()}</div>
          )}
        </kui-collapse>
      );
    };
  },
});
