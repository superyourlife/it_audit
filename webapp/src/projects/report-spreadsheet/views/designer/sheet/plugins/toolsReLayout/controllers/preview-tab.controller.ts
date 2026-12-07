import {
  Disposable,
  ICommandService,
  Inject,
  Injector,
  IUniverInstanceService,
} from "@univerjs/core";
import { ComponentManager, IMenuManagerService } from "@univerjs/ui";

import { ExtendRibbonPosition } from "../const";
import { PositionOperation } from "../commands/position";
import { CustomMenuItemPositionFactory } from "./menu/position.menu";
import { teleportVueComponent } from "../../../utils";
import { PagiSize, PagiSizeProps } from "../components/PageSize";
import { PagiSettingOperation } from "../commands/pagisetting";
import { CustomMenuItemPagiSettingFactory } from "./menu/pagisetting.menu";
import { AutoQueryOperation } from "../commands/autoquery";
import { CustomMenuItemAutoQueryFactory } from "./menu/autoquery.menu";
import { AutoRefreshOperation } from "../commands/autorefresh";
import { CustomMenuItemAutoRefreshFactory } from "./menu/autorefresh.menu";
import { RefreshInput, RefreshInputProps } from "../components/RefreshInput";
import { ModeOperation } from "../commands/mode";
import { CustomMenuItemModeFactory } from "./menu/mode.menu";
import { ToolbarSettingOperation } from "../commands/toolbarsetting";
import ToolbarSetting from "../components/ToolbarSetting";
import { CustomMenuItemToolbarSettingFactory } from "./menu/toolbarsetting.menu";
import { FormDesignOperation } from "../commands/formdesign";
import { CustomMenuItemFormDesignFactory } from "./menu/formdesign.menu";
import FormDesigner from "/@/projects/report-spreadsheet/views/designer/form-designer";
import { UniverType } from "@univerjs/protocol";
import { ShowFormOperation } from "../commands/showForm";
import { CustomMenuItemShowFormFactory } from "./menu/showform.menu";
import { QueryFormMutation } from "../commands/queryForm";

export class PreviewTabController extends Disposable {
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
      PositionOperation,
      PagiSettingOperation,
      AutoQueryOperation,
      AutoRefreshOperation,
      ModeOperation,
      ToolbarSettingOperation,
      FormDesignOperation,
      ShowFormOperation,
      QueryFormMutation,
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
      componentManager.register(
        "PagiSize",
        teleportVueComponent(PagiSize, reportId, PagiSizeProps),
        {
          framework: "vue3",
        },
      ),
    );
    this.disposeWithMe(
      componentManager.register(
        "RefreshInput",
        teleportVueComponent(RefreshInput, reportId, RefreshInputProps),
        {
          framework: "vue3",
        },
      ),
    );
    this.disposeWithMe(
      componentManager.register("ToolbarSetting", teleportVueComponent(ToolbarSetting, reportId), {
        framework: "vue3",
      }),
    );
    this.disposeWithMe(
      componentManager.register("FormDesigner", teleportVueComponent(FormDesigner, reportId), {
        framework: "vue3",
      }),
    );
  }

  /**
   * register menu items
   */
  private _initMenus(): void {
    this._menuMangerService.mergeMenu({
      [ExtendRibbonPosition.PREVIEW]: {
        order: 0,
        ["group"]: {
          order: 0,
          [PositionOperation.id]: {
            order: 10,
            menuItemFactory: CustomMenuItemPositionFactory,
          },
          [PagiSettingOperation.id]: {
            order: 11,
            menuItemFactory: CustomMenuItemPagiSettingFactory,
          },
          [ModeOperation.id]: {
            order: 12,
            menuItemFactory: CustomMenuItemModeFactory,
          },
          [ToolbarSettingOperation.id]: {
            order: 13,
            menuItemFactory: CustomMenuItemToolbarSettingFactory,
          },
          [FormDesignOperation.id]: {
            order: 14,
            menuItemFactory: CustomMenuItemFormDesignFactory,
          },
          [ShowFormOperation.id]: {
            order: 15,
            menuItemFactory: CustomMenuItemShowFormFactory,
          },
        },
        ["group1"]: {
          order: 1,
          [AutoQueryOperation.id]: {
            order: 10,
            menuItemFactory: CustomMenuItemAutoQueryFactory,
          },
          [AutoRefreshOperation.id]: {
            order: 11,
            menuItemFactory: CustomMenuItemAutoRefreshFactory,
          },
        },
      },
    });
  }
}
