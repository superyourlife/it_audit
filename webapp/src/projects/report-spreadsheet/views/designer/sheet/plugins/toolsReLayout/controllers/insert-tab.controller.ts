import {
  Disposable,
  ICommandService,
  Inject,
  Injector,
  IUniverInstanceService,
} from "@univerjs/core";
import { ComponentManager, IMenuManagerService } from "@univerjs/ui";
import { ExtendRibbonPosition } from "../const";
import { teleportVueComponent } from "../../../utils/vue-component";

import { InsertTextCommand } from "../commands/insertText";
import {
  InsertSlashHeaderCommand,
  InsertSlashHeaderImageCommand,
} from "../commands/insertSlashHeader";
import { InsertImageCommand } from "../commands/insertImage";
import { InsertDataColumnCommand } from "../commands/insertDataColumn";

import { InsertTextMenuItemFactory } from "./menu/insertText.menu";
import { InsertSlashHeaderMenuItemFactory } from "./menu/insertSlashHeader.menu";
import { InsertImageMenuItemFactory } from "./menu/insertImage.menu";
import { InsertDataColumnMenuItemFactory } from "./menu/insertDataColumn.menu";

import ImageSelector from "../components/ImageSelector/index";
import SlashHeaderConfigure from "../components/SlashHeaderConfigure/index";
import DataColumnSelector from "../components/DataColumnSelector/index";
import { UniverType } from "@univerjs/protocol";
import { InsertFormulaCommand } from "../commands/insertFormula";
import { InsertFormulaMenuItemFactory } from "./menu/insertFormula.menu";

export class InsertTabController extends Disposable {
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

  private _initCommands(): void {
    [
      InsertTextCommand,
      InsertSlashHeaderCommand,
      InsertImageCommand,
      InsertDataColumnCommand,
      InsertFormulaCommand,
      InsertSlashHeaderImageCommand,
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
    componentManager.register("ImageSelector", teleportVueComponent(ImageSelector, reportId), {
      framework: "vue3",
    });
    componentManager.register(
      "SlashHeaderConfigure",
      teleportVueComponent(SlashHeaderConfigure, reportId),
      {
        framework: "vue3",
      },
    );
    componentManager.register(
      "DataColumnSelector",
      teleportVueComponent(DataColumnSelector, reportId),
      {
        framework: "vue3",
      },
    );
  }

  private _initMenus(): void {
    this._menuMangerService.mergeMenu({
      [ExtendRibbonPosition.INSERT]: {
        order: 0,
        ["group"]: {
          order: 0,
          [InsertTextCommand.id]: {
            order: 0,
            menuItemFactory: InsertTextMenuItemFactory,
          },
          [InsertSlashHeaderCommand.id]: {
            order: 0,
            menuItemFactory: InsertSlashHeaderMenuItemFactory,
          },
          [InsertImageCommand.id]: {
            order: 0,
            menuItemFactory: InsertImageMenuItemFactory,
          },
          [InsertFormulaCommand.id]: {
            order: 0,
            menuItemFactory: InsertFormulaMenuItemFactory,
          },
          [InsertDataColumnCommand.id]: {
            order: 2,
            menuItemFactory: InsertDataColumnMenuItemFactory,
          },
        },
      },
    });
  }
}
