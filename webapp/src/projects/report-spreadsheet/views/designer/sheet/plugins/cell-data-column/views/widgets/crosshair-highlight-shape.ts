import type { IShapeProps, UniverRenderingContext } from "@univerjs/engine-render";
import { Rect, Shape } from "@univerjs/engine-render";

export interface IParentCellHighlightShapeProps extends IShapeProps {
  isLeft: boolean;
  isTop: boolean;
}

export class ParentCellHighlightShape extends Shape<IParentCellHighlightShapeProps> {
  private _props: IParentCellHighlightShapeProps | undefined;
  constructor(key?: string, props?: IParentCellHighlightShapeProps) {
    super(key, props);
    this._props = props;

    if (props) {
      this.setShapeProps(props);
    }
  }

  setShapeProps(props: Partial<IParentCellHighlightShapeProps>): void {
    this.transformByState({
      width: props.width!,
      height: props.height!,
    });
  }

  protected override _draw(ctx: CanvasRenderingContext2D): void {
    // 绘制蒙层
    Rect.drawWith(ctx as UniverRenderingContext, {
      width: this.width,
      height: this.height,
      fill: "rgba(0, 0, 255, 0.1)",
      stroke: undefined,
      strokeWidth: 0,
      evented: false,
    });

    ctx.save();
    ctx.fillStyle = "blue";
    ctx.font = "normal 14px Arial";
    if (this._props?.isLeft) {
      ctx.fillText("↓", 5, this.height / 2 + 6);
    } else if (this._props?.isTop) {
      ctx.fillText("→", this.width / 2 + 6, 10);
    }

    ctx.restore();
  }
}
