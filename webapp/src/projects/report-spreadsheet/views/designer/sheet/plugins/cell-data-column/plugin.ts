import type { Dependency } from "@univerjs/core";
import type { IUniverDataColumnConfig } from "./controllers/config.schema";
import {
  IConfigService,
  Inject,
  Injector,
  merge,
  Plugin,
  touchDependencies,
  UniverInstanceType,
} from "@univerjs/core";
import { IRenderManagerService } from "@univerjs/engine-render";
import { defaultPluginConfig, DATA_COLUMN_PLUGIN_CONFIG_KEY } from "./controllers/config.schema";
import { DataColumnParentCellHighlightRenderController } from "./views/widgets/crosshair-highlight.render-controller";
import { UpdateParentCellController } from "./controllers/update-parent-cell.controller";
import { UpdateDataColumnController } from "./controllers/update-data-column.controller";
import { ISheetClipboardService } from "@univerjs/sheets-ui";
import { SheetClipboardService } from "./services/clipboard/clipboard.service";
import { SheetCopyPasteController } from "./controllers/sheet-copy-paste.controller";

export class DataColumnPlugin extends Plugin {
  static override pluginName: string = "DATA_COLUMN_PLUGIN";
  static override type = UniverInstanceType.UNIVER_SHEET;

  constructor(
    private readonly _config: Partial<IUniverDataColumnConfig> = defaultPluginConfig,
    @Inject(Injector) protected readonly _injector: Injector,
    @IRenderManagerService private readonly _renderManagerService: IRenderManagerService,
    @IConfigService private readonly _configService: IConfigService,
  ) {
    super();

    // Manage the plugin configuration.
    const { ...rest } = merge({}, defaultPluginConfig, this._config);
    this._configService.setConfig(DATA_COLUMN_PLUGIN_CONFIG_KEY, rest);
  }

  override onStarting(): void {
    const dependencies: Dependency[] = [
      [DataColumnParentCellHighlightRenderController],
      [UpdateParentCellController],
      [UpdateDataColumnController],
      [SheetCopyPasteController],
    ];
    dependencies.forEach((dependency) => this._injector.add(dependency));

    this._injector.replace([ISheetClipboardService, { useClass: SheetClipboardService }]);
  }

  override onReady(): void {
    touchDependencies(this._injector, [
      [UpdateParentCellController],
      [UpdateDataColumnController],
      [SheetCopyPasteController],
    ]);
    this._renderManagerService.registerRenderModule(UniverInstanceType.UNIVER_SHEET, [
      DataColumnParentCellHighlightRenderController,
    ] as Dependency);
  }
}
