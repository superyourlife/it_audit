import { Disposable, ICommandService, Inject, Injector } from "@univerjs/core";
import { IMenuManagerService, MenuItemType, ContextMenuPosition, ContextMenuGroup } from "@univerjs/ui";
import {
  DuplicateRowHeaderMutation,
  DuplicateRowHeaderOperation,
} from "../commands/duplicateRowHeader";
import {
  DuplicateRowFooterMutation,
  DuplicateRowFooterOperation,
} from "../commands/duplicateRowFooter";
import {
  DuplicateColHeaderMutation,
  DuplicateColHeaderOperation,
} from "../commands/duplicateColHeader";
import {
  DuplicateColFooterMutation,
  DuplicateColFooterOperation,
} from "../commands/duplicateColFooter";
import {
  DuplicateRowColRemoveMutation,
  DuplicateRowColRemoveOperation,
} from "../commands/duplicateRowColRemove";
import { duplicateRowColRemoveFactory } from "./menu/duplicaterowcolremove.menu";
import { SetRowHeightMenuItemFactory } from "./menu/setrowheight.menu";
import { SetRowHeightCommand, SetColWidthCommand } from '@univerjs/sheets';
import { SetColWidthMenuItemFactory } from "./menu/setcolwidth.menu";

export class RowColHeaderController extends Disposable {
  constructor(
    @Inject(Injector) private readonly _injector: Injector,
    @ICommandService private readonly _commandService: ICommandService,
    @IMenuManagerService
    private readonly _menuMangerService: IMenuManagerService,
  ) {
    super();
    this._initCommands();
    this._initMenus();
  }

  /**
   * register commands
   */
  private _initCommands(): void {
    [
      DuplicateRowHeaderOperation,
      DuplicateRowHeaderMutation,
      DuplicateRowFooterOperation,
      DuplicateRowFooterMutation,
      DuplicateColHeaderOperation,
      DuplicateColHeaderMutation,
      DuplicateColFooterOperation,
      DuplicateColFooterMutation,
      DuplicateRowColRemoveOperation,
      DuplicateRowColRemoveMutation,
    ].forEach((c) => {
      this.disposeWithMe(this._commandService.registerCommand(c));
    });
  }

  /**
   * register menu items
   */
  private _initMenus(): void {
    const setDupTitleRowMenuItemFactory = () => ({
      id: DuplicateRowHeaderOperation.id,
      title: "contextMenu.repeatRowHeader",
      tooltip: "contextMenu.repeatRowHeader",
      icon: "", // icon name
      type: MenuItemType.BUTTON,
    });

    const setDupTitleColMenuItemFactory = () => ({
      id: DuplicateColHeaderOperation.id,
      title: "contextMenu.repeatColHeader",
      tooltip: "contextMenu.repeatColHeader",
      icon: "", // icon name
      type: MenuItemType.BUTTON,
    });

    const setDupEndRowMenuItemFactory = () => ({
      id: DuplicateRowFooterOperation.id,
      title: "contextMenu.repeatRowFooter",
      tooltip: "contextMenu.repeatRowFooter",
      icon: "", // icon name
      type: MenuItemType.BUTTON,
    });

    const setDupEndColMenuItemFactory = () => ({
      id: DuplicateColFooterOperation.id,
      title: "contextMenu.repeatColFooter",
      tooltip: "contextMenu.repeatColFooter",
      icon: "", // icon name
      type: MenuItemType.BUTTON,
    });

    this._menuMangerService.mergeMenu({
      [ContextMenuPosition.ROW_HEADER]: {
        order: 1,
        [ContextMenuGroup.LAYOUT]: {
          order: 1,
          [SetRowHeightCommand.id]: {
            order: 3,
            menuItemFactory: SetRowHeightMenuItemFactory,
          },
        },

        [DuplicateRowHeaderOperation.id]: {
          order: 1,
          menuItemFactory: setDupTitleRowMenuItemFactory,
        },
        [DuplicateRowFooterOperation.id]: {
          order: 2,
          menuItemFactory: setDupEndRowMenuItemFactory,
        },
        [DuplicateRowColRemoveOperation.id]: {
          order: 3,
          menuItemFactory: duplicateRowColRemoveFactory,
        },
      },
      [ContextMenuPosition.COL_HEADER]: {
        order: 0,
        [ContextMenuGroup.LAYOUT]: {
          order: 1,
          [SetColWidthCommand.id]: {
            order: 3,
            menuItemFactory: SetColWidthMenuItemFactory,
          },
        },
        [DuplicateColHeaderOperation.id]: {
          order: 1,
          menuItemFactory: setDupTitleColMenuItemFactory,
        },
        [DuplicateColFooterOperation.id]: {
          order: 2,
          menuItemFactory: setDupEndColMenuItemFactory,
        },
        [DuplicateRowColRemoveOperation.id]: {
          order: 3,
          menuItemFactory: duplicateRowColRemoveFactory,
        },
      },
    });
  }
}
