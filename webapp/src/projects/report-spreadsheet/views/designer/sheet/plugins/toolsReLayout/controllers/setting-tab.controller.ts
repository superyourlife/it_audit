import {
  Disposable,
  ICommandService,
  Inject,
  Injector,
  IUniverInstanceService,
} from "@univerjs/core";
import { ComponentManager, IMenuManagerService } from "@univerjs/ui";

import { ExtendRibbonPosition } from "../const";
import {
  SetWatermarkMutation,
  SetWatermarkOperation,
  WatermarkOperation,
} from "../commands/watermark";
import { CustomMenuItemWatermarkFactory } from "./menu/watermark.menu";
import { teleportVueComponent } from "../../../utils";
import Watermark from "../components/Watermark";
import {
  ReportTypeMutation,
  ReportTypeOperation,
  SetPermissionMutation,
} from "../commands/reporttype";
import { CustomMenuItemReportTypeFactory } from "./menu/reporttype.menu";
import { SignatureOperation } from "../commands/signature";
import { CustomMenuItemSignatureFactory } from "./menu/signature.menu";
import Signature from "../components/Signature";
import { ExportSettingMutation, ExportSettingOperation } from "../commands/exportsetting";
import { CustomMenuItemExportSettingFactory } from "./menu/exportsetting.menu";
import ExportSetting from "../components/ExportSetting";
import { ShortCutOperation } from "../commands/shortcut";
import { CustomMenuItemShortCutFactory } from "./menu/shortcut.menu";
import { ParamSettingMutation, ParamSettingOperation } from "../commands/paramsetting";
import ParamSetting from "../components/ParamSetting";
import { CustomMenuItemParamSettingFactory } from "./menu/paramsetting.menu";
import { UniverType } from "@univerjs/protocol";
import { ConditionPopupMutation, ConditionPopupOperation } from "../commands/conditionPopup";
import ConditionPopup from "../components/ConditionPopup";
import { CustomMenuItemConditionPopupFactory } from "./menu/conditionpopup.menu";
import { AutoSaveOperation } from "../commands/autosave";
import { CustomMenuItemAutoSaveFactory } from "./menu/autosave.menu";
import { DataSubjectParamMutation } from "../commands/dataSubjectParam.ts";
import PickTheme from "../components/PickTheme/index.tsx";
import {
  ThemeCellBlockOperation,
  ThemePickOperation,
  ThemeSettingMutation,
  ThemeSettingOperation,
} from "../commands/themesetting.ts";
import { CustomMenuItemThemeSettingFactory } from "./menu/themesetting.menu.ts";

export class SettingTabController extends Disposable {
  constructor(
    @Inject(Injector) private readonly _injector: Injector,
    @ICommandService private readonly _commandService: ICommandService,
    @IMenuManagerService
    private readonly _menuMangerService: IMenuManagerService,
    @Inject(ComponentManager)
    private readonly _componentManager: ComponentManager,
    @Inject(IUniverInstanceService)
    private _univerInstanceService: IUniverInstanceService,
  ) {
    super();
    this._initCommands();
    this._registerComponents();
    this._initMenus();
  }

  /**
   * register commands
   */
  private _initCommands(): void {
    [
      ReportTypeOperation,
      WatermarkOperation,
      SignatureOperation,
      ExportSettingOperation,
      ShortCutOperation,
      ParamSettingOperation,
      ConditionPopupOperation,
      SetWatermarkOperation,
      SetWatermarkMutation,
      ReportTypeMutation,
      SetPermissionMutation,
      AutoSaveOperation,
      ParamSettingMutation,
      DataSubjectParamMutation, // 数据主题参数设置
      ExportSettingMutation,
      ConditionPopupMutation,
      ThemeSettingOperation,
      ThemePickOperation,
      ThemeSettingMutation,
      ThemeCellBlockOperation,
    ].forEach((c) => {
      this.disposeWithMe(this._commandService.registerCommand(c));
    });
  }

  /**
   * register icon components
   */
  private _registerComponents(): void {
    const workbook = this._univerInstanceService.getCurrentUnitOfType(UniverType.UNIVER_SHEET);
    const reportId = workbook?.getUnitId();
    const componentManager = this._componentManager;
    this.disposeWithMe(
      componentManager.register("Watermark", teleportVueComponent(Watermark, reportId), {
        framework: "vue3",
      }),
    );
    this.disposeWithMe(
      componentManager.register("Signature", teleportVueComponent(Signature, reportId), {
        framework: "vue3",
      }),
    );
    this.disposeWithMe(
      componentManager.register("ExportSetting", teleportVueComponent(ExportSetting, reportId), {
        framework: "vue3",
      }),
    );
    this.disposeWithMe(
      componentManager.register("ParamSetting", teleportVueComponent(ParamSetting, reportId), {
        framework: "vue3",
      }),
    );
    this.disposeWithMe(
      componentManager.register("ConditionPopup", teleportVueComponent(ConditionPopup, reportId), {
        framework: "vue3",
      }),
    );
    this.disposeWithMe(
      componentManager.register("PickTheme", teleportVueComponent(PickTheme, reportId), {
        framework: "vue3",
      }),
    );
  }

  /**
   * register menu items
   */
  private _initMenus(): void {
    this._menuMangerService.mergeMenu({
      [ExtendRibbonPosition.SETTING]: {
        order: 0,
        ["group"]: {
          order: 0,
          [ReportTypeOperation.id]: {
            order: 10,
            menuItemFactory: CustomMenuItemReportTypeFactory,
          },
          [ParamSettingOperation.id]: {
            order: 11,
            menuItemFactory: CustomMenuItemParamSettingFactory,
          },
          [WatermarkOperation.id]: {
            order: 12,
            menuItemFactory: CustomMenuItemWatermarkFactory,
          },
          [SignatureOperation.id]: {
            order: 13,
            menuItemFactory: CustomMenuItemSignatureFactory,
          },
          [ExportSettingOperation.id]: {
            order: 14,
            menuItemFactory: CustomMenuItemExportSettingFactory,
          },
          [ConditionPopupOperation.id]: {
            order: 15,
            menuItemFactory: CustomMenuItemConditionPopupFactory,
          },
          [ThemeSettingOperation.id]: {
            order: 16,
            menuItemFactory: CustomMenuItemThemeSettingFactory,
          },
        },
        ["group1"]: {
          order: 1,
          [ShortCutOperation.id]: {
            order: 10,
            menuItemFactory: CustomMenuItemShortCutFactory,
          },
        },
        ["group2"]: {
          order: 1,
          [AutoSaveOperation.id]: {
            order: 10,
            menuItemFactory: CustomMenuItemAutoSaveFactory,
          },
        },
      },
    });
  }
}
