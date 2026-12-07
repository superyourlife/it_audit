import { Disposable, ICommandService, Inject, Injector } from "@univerjs/core";
import {
  IMenuManagerService,
  RibbonPosition,
  RibbonStartGroup,
  ComponentManager,
} from "@univerjs/ui";
import { SetBorderBasicCommand, SetBackgroundColorCommand } from "@univerjs/sheets";
import {
  SetRangeFontFamilyCommand,
  SetRangeFontSizeCommand,
  SetRangeTextColorCommand,
} from "@univerjs/sheets-ui";
import { ExtendRibbonStartGroup } from "../const";
import clearMenuMenuItem, { CLEAR_SELECTION_MENU_ID } from "./menu/clear.menu";
import { CustomMenuItemOnceFormatFactory } from "./menu/onceFormat.menu";
import { OnceFormatOperation } from "../commands/onceFormat";

// 复制、粘贴、清除、合并单元格、新增、删除单元格（代表推的方向）、新增行列（行宽、列高）、冻结
export class StartTabController extends Disposable {
  constructor(
    @Inject(Injector) private readonly _injector: Injector,
    @ICommandService private readonly _commandService: ICommandService,
    @IMenuManagerService
    private readonly _menuMangerService: IMenuManagerService,
    @Inject(ComponentManager)
    private readonly _componentManager: ComponentManager,
  ) {
    super();
    this._initMenus();
    this._initCommands();
  }

  private _initCommands(): void {
    [OnceFormatOperation].forEach((c) => {
      this.disposeWithMe(this._commandService.registerCommand(c));
    });
  }

  /**
   * register menu items
   */
  private _initMenus(): void {
    this._menuMangerService.mergeMenu({
      [RibbonPosition.START]: {
        order: 0,
        [ExtendRibbonStartGroup.COMMON_USED]: {
          order: 0,
          [OnceFormatOperation.id]: {
            order: 1,
            menuItemFactory: CustomMenuItemOnceFormatFactory,
          },
          // [SheetCutCommand.id]: {
          //   order: 2,
          //   menuItemFactory: CutMenuItemFactory,
          // },
          // [SheetCopyCommand.id]: {
          //   order: 3,
          //   menuItemFactory: CustomMenuItemCopyFactory,
          // },
          // [SheetPasteCommand.id]: {
          //   order: 4,
          //   menuItemFactory: CustomMenuItemPasteFactory,
          // },
          [CLEAR_SELECTION_MENU_ID]: {
            ...clearMenuMenuItem,
            order: 5,
          },
        },
        [RibbonStartGroup.FORMAT]: {
          order: 1,

          [SetRangeFontFamilyCommand.id]: {
            order: 0,
          },
          [SetRangeFontSizeCommand.id]: {
            order: 0,
          },
          [SetBorderBasicCommand.id]: {
            order: 7,
          },
          [SetRangeTextColorCommand.id]: {
            order: 10,
          },
          [SetBackgroundColorCommand.id]: {
            order: 9,
          },
        },
      },
    });
  }
}
