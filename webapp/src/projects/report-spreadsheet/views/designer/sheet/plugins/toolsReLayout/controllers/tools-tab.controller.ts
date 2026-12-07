import {
  Disposable,
  ICommandService,
  Inject,
  Injector,
  IUniverInstanceService,
} from "@univerjs/core";
import {
  IMenuManagerService,
  MenuManagerPosition,
  RibbonPosition,
  ComponentManager,
  ContextMenuPosition,
  ContextMenuGroup,
} from "@univerjs/ui";
import { ExtendRibbonPosition } from "../const";
import { defineIcon } from "/@/projects/report-spreadsheet/components/svg-icon";
import { iconList } from "../components/icon";
import CustomMenuItem from "/@/projects/report-spreadsheet/components/custom-menu-item";
import { RenameOperation, SetRenameMutation, SetRenameOperation } from "../commands/rename";
import { CustomMenuItemRenameFactory } from "./menu/rename.menu";
import Rename from "../components/Rename";
import { teleportVueComponent } from "../../../utils";
import { UniverType } from "@univerjs/protocol";
import { CustomPagiOperation, CustonPagiMutation } from "../commands/customPagi";

export class ToolsTabController extends Disposable {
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
      RenameOperation,
      SetRenameOperation,
      SetRenameMutation,
      CustomPagiOperation,
      CustonPagiMutation,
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
    iconList.forEach((icon) => {
      this.disposeWithMe(
        componentManager.register(
          icon.componentName,
          defineIcon(icon.componentName, icon.iconName),
          {
            framework: "vue3",
          },
        ),
      );
    });
    this.disposeWithMe(
      componentManager.register("CustomMenuItem", CustomMenuItem, {
        framework: "vue3",
      }),
    );
    this.disposeWithMe(
      componentManager.register("Rename", teleportVueComponent(Rename, reportId), {
        framework: "vue3",
      }),
    );
  }

  /**
   * register menu items
   */
  private _initMenus(): void {
    this._menuMangerService.mergeMenu({
      [MenuManagerPosition.RIBBON]: {
        [RibbonPosition.START]: {
          order: 0,
        },
        [RibbonPosition.INSERT]: {
          order: 0,
        },
        [ExtendRibbonPosition.PAGE]: {
          order: 0,
        },
        [ExtendRibbonPosition.PREVIEW]: {
          order: 0,
        },
        [ExtendRibbonPosition.SETTING]: {
          order: 0,
        },
      },
      [MenuManagerPosition.CONTEXT_MENU]: {
        [ContextMenuPosition.FOOTER_TABS]: {
          [ContextMenuGroup.OTHERS]: {
            [RenameOperation.id]: {
              order: 3,
              menuItemFactory: CustomMenuItemRenameFactory,
            },
          },
        },
      },
    });
  }
}
