import type { IRange, Workbook, Worksheet } from "@univerjs/core";
import {
  type IRenderContext,
  type IRenderModule,
  type Scene,
  type SpreadsheetSkeleton,
} from "@univerjs/engine-render";
import type { ISelectionWithStyle } from "@univerjs/sheets";
import { ColorKit, Disposable, IContextService, Inject } from "@univerjs/core";
import {
  IRefSelectionsService,
  REF_SELECTIONS_ENABLED,
  SheetsSelectionsService,
} from "@univerjs/sheets";
import { getCoordByCell, SheetSkeletonManagerService } from "@univerjs/sheets-ui";
import { combineLatest, map, merge, startWith } from "rxjs";
import { DATA_COLUMN_PARENT_CELL_HIGHLIGHT_Z_INDEX } from "../../const";
import { ParentCellRangeCollection } from "../../util";
import { ParentCellHighlightShape } from "./crosshair-highlight-shape";
import {
  convertCellAddressToIndex,
  isDataColumnCell,
  isExpandH,
  isExpandV,
  isSelectSingleUnit,
} from "../../../../utils";

interface IRangeWithIsLeftIsTop extends IRange {
  isLeft: boolean;
  isTop: boolean;
}

export class DataColumnParentCellHighlightRenderController
  extends Disposable
  implements IRenderModule
{
  private _shapes: ParentCellHighlightShape[] = [];
  private _rangeCollection = new ParentCellRangeCollection();
  private _color: string = "rgba(0,0,0,0.6)";

  constructor(
    private readonly _context: IRenderContext<Workbook>,
    @Inject(SheetSkeletonManagerService)
    private readonly _sheetSkeletonManagerService: SheetSkeletonManagerService,
    @Inject(SheetsSelectionsService)
    private readonly _sheetsSelectionsService: SheetsSelectionsService,
    @Inject(IContextService)
    private readonly _contextService: IContextService,
    @IRefSelectionsService private readonly _refSelectionsService: SheetsSelectionsService,
  ) {
    super();

    this._initRenderListener();
  }

  private _transformSelection(
    selectionData: Readonly<ISelectionWithStyle>,
    sheet: Worksheet,
  ): void {
    if (!selectionData) {
      return;
    }
    const { startRow, startColumn } = selectionData.range;
    const customMetadata = sheet.getCell(startRow, startColumn)?.custom;
    if (!customMetadata) return;

    // if (!isDataColumnCell(customMetadata)) return;

    let leftParentCellRange;
    let topParentCellRange;
    const { leftParentType, topParentType, leftParentCell, topParentCell } =
      customMetadata as Record<string, any>;

    // 1. 都是"无"
    if (!leftParentType && !topParentType) return;

    // 2. 默认左父格，向左找最近的纵向扩展数据列
    if (leftParentType === "default" && startColumn > 0) {
      let index = startColumn - 1;
      while (index >= 0) {
        const mergeCell = sheet.getMergedCell(startRow, index);
        const cell = sheet.getCell(startRow, index);
        const leftCellCustomMetadata = cell?.custom;

        // 2.1 且为数据列单元格
        if (isDataColumnCell(leftCellCustomMetadata) && isExpandV(leftCellCustomMetadata)) {
          leftParentCellRange = mergeCell
            ? {
                ...mergeCell,
                isLeft: true,
              }
            : {
                startRow: startRow,
                endRow: startRow,
                startColumn: index,
                endColumn: index,
                isLeft: true,
              };
          break;
        }
        index--;
      }
    }

    // 自定义的优先级最高
    else if (leftParentType === "custom") {
      const cell = convertCellAddressToIndex(leftParentCell);
      leftParentCellRange = cell && {
        startRow: cell.row,
        endRow: cell.row,
        startColumn: cell.column,
        endColumn: cell.column,
        isLeft: true,
      };
    }

    // 默认上父格，向上找最近的扩展数据列
    if (topParentType == "default") {
      let index = startRow - 1;
      while (index >= 0) {
        const mergeCell = sheet.getMergedCell(index, startColumn);
        const cell = sheet.getCell(index, startColumn);
        const leftCellCustomMetadata = cell?.custom;

        // 2.1 且为数据列单元格
        if (isDataColumnCell(leftCellCustomMetadata) && isExpandH(leftCellCustomMetadata)) {
          topParentCellRange = mergeCell
            ? {
                ...mergeCell,
                isTop: true,
              }
            : {
                startRow: index,
                endRow: index,
                startColumn: startColumn,
                endColumn: startColumn,
                isTop: true,
              };
          break;
        }
        index--;
      }
    } else if (topParentType === "custom") {
      const cell = convertCellAddressToIndex(topParentCell);
      topParentCellRange = cell && {
        startRow: cell.row,
        endRow: cell.row,
        startColumn: cell.column,
        endColumn: cell.column,
        isTop: true,
      };
    }

    if (leftParentCellRange) {
      this._rangeCollection.addRange(leftParentCellRange);
    }

    if (topParentCellRange) {
      this._rangeCollection.addRange(topParentCellRange);
    }
  }

  private _initRenderListener(): void {
    const workbook = this._context.unit;

    this.disposeWithMe(
      combineLatest([
        this._contextService.subscribeContextValue$(REF_SELECTIONS_ENABLED).pipe(startWith(false)),
        this._sheetSkeletonManagerService.currentSkeleton$,
        merge(
          this._sheetsSelectionsService.selectionMoveStart$,
          this._sheetsSelectionsService.selectionMoving$,
          this._sheetsSelectionsService.selectionMoveEnd$,
          this._sheetsSelectionsService.selectionSet$,
          workbook.activeSheet$.pipe(
            map(() => this._sheetsSelectionsService.getCurrentSelections()),
          ),
        ),
        merge(
          this._refSelectionsService.selectionMoveStart$,
          this._refSelectionsService.selectionMoving$,
          this._refSelectionsService.selectionMoveEnd$,
          this._sheetsSelectionsService.selectionSet$,
          workbook.activeSheet$.pipe(map(() => this._refSelectionsService.getCurrentSelections())),
        ),
      ]).subscribe(([refSelectionEnabled, _, normalSelections, refSelection]) => {
        this._clear();

        const selections = refSelectionEnabled ? refSelection : normalSelections;

        if (selections?.[0] && isSelectSingleUnit(selections?.[0])) {
          this._rangeCollection.reset();
          this._transformSelection(selections[0], workbook.getActiveSheet());
          this.render(this._rangeCollection.getRanges() as IRangeWithIsLeftIsTop[]);
        }
      }),
    );
  }

  private _clear(): void {
    this._shapes.forEach((shape) => {
      shape.dispose();
    });
    this._shapes = [];
  }

  private _addShapes(
    range: IRangeWithIsLeftIsTop,
    index: number,
    scene: Scene,
    skeleton: SpreadsheetSkeleton,
  ): void {
    const { startRow, endRow, startColumn, endColumn, isLeft, isTop } = range;
    const startPosition = getCoordByCell(startRow, startColumn, scene, skeleton);
    const endPosition = getCoordByCell(endRow, endColumn, scene, skeleton);
    const { startX, startY } = startPosition;
    const { endX, endY } = endPosition;
    const width = endX - startX;
    const height = endY - startY;

    const shapeProps = {
      left: startX,
      top: startY,
      color: new ColorKit(this._color).toRgb(),
      width,
      height,
      zIndex: DATA_COLUMN_PARENT_CELL_HIGHLIGHT_Z_INDEX,
      evented: false,
      isLeft,
      isTop,
    };

    const currentShapes = new ParentCellHighlightShape(`crosshair-${index}`, shapeProps);
    this._shapes.push(currentShapes);
    scene.addObject(currentShapes);
  }

  render(ranges: IRangeWithIsLeftIsTop[]): void {
    const skeleton = this._sheetSkeletonManagerService.getCurrentSkeleton();
    if (!skeleton) {
      return;
    }

    const { scene } = this._context;
    this._clear();
    for (let i = 0; i < ranges.length; i++) {
      const range = ranges[i];
      this._addShapes(range, i, scene, skeleton);
    }
    scene.makeDirty(true);
  }

  override async dispose(): Promise<void> {
    super.dispose();
  }
}
