import {
  Disposable,
  ICommandService,
  Inject,
  Injector,
  IUniverInstanceService,
} from "@univerjs/core";
import { ComponentManager, IMenuManagerService } from "@univerjs/ui";

import { PageBreakMutation, PageBreakOperation } from "../commands/pagebreak";
import {
  MorePaddingOperation,
  PagePaddingMutation,
  PagePaddingOperation,
} from "../commands/pagepadding";
import { ExtendRibbonPosition } from "../const";
import { CustomMenuItemPageBreakFactory } from "./menu/pagebreak.menu";
import { CustomMenuItemPagePaddingFactory } from "./menu/pagepadding.menu";
import { PageOrientationMutation, PageOrientationOperation } from "../commands/pageorientation";
import { CustomMenuItemPageOrientationFactory } from "./menu/pageorientation.menu";
import { PageSizeMutation, PageSizeOperation } from "../commands/pagesize";
import { CustomMenuItemPageSizeFactory } from "./menu/pagesize.menu";
import { PageScaleMutation, PageScaleOperation } from "../commands/pagescale";
import { CustomMenuItemPageScaleFactory } from "./menu/pagescale.menu";
import { teleportVueComponent } from "../../../utils/vue-component";
import { ScaleInput, ScaleInputProps } from "../components/ScaleInput";
import { PageOrderOperation } from "../commands/pageorder";
import { CustomMenuItemPageOrderFactory } from "./menu/pageorder.menu";
import { PageHeaderOperation } from "../commands/pageheader";
import { CustomMenuItemPageHeaderFactory } from "./menu/pageheader.menu";
import PageSetting from "../components/PageSetting";
import {
  BackgroundOperation,
  SetBackgroundMutation,
  SetBackgroundOperation,
} from "../commands/background";
import { CustomMenuItemBackgroundFactory } from "./menu/background.menu";
import Background from "../components/Background";
import { OtherStripeOperation, StripeMutation, StripeOperation } from "../commands/stripe";
import { CustomMenuItemStripeFactory } from "./menu/stripe.menu";
import { UniverType } from "@univerjs/protocol";
import { SizeInput, SizeInputProps } from "../components/SizeInput";
import StripeSetting from "../components/StripeSetting";
import { MoreStripe, MoreStripeProps } from "../components/MoreStripe";
import { MorePadding, MorePaddingProps } from "../components/MorePadding";
import PaddingSetting from "../components/PaddingSetting";

export class PageTabController extends Disposable {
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
      PageBreakOperation,
      PagePaddingOperation,
      PagePaddingMutation,
      MorePaddingOperation,
      PageOrientationOperation,
      PageSizeOperation,
      PageScaleOperation,
      PageOrderOperation,
      PageHeaderOperation,
      BackgroundOperation,
      StripeOperation,
      StripeMutation,
      OtherStripeOperation,
      PageBreakMutation,
      PageOrientationMutation,
      PageSizeMutation,
      PageScaleMutation,
      SetBackgroundOperation,
      SetBackgroundMutation,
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
        "ScaleInput",
        teleportVueComponent(ScaleInput, reportId, ScaleInputProps),
        {
          framework: "vue3",
        },
      ),
    );
    this.disposeWithMe(
      componentManager.register(
        "SizeInput",
        teleportVueComponent(SizeInput, reportId, SizeInputProps),
        {
          framework: "vue3",
        },
      ),
    );
    this.disposeWithMe(
      componentManager.register("PageSetting", teleportVueComponent(PageSetting, reportId), {
        framework: "vue3",
      }),
    );

    this.disposeWithMe(
      componentManager.register("Background", teleportVueComponent(Background, reportId), {
        framework: "vue3",
      }),
    );
    this.disposeWithMe(
      componentManager.register("StripeSetting", teleportVueComponent(StripeSetting, reportId), {
        framework: "vue3",
      }),
    );
    this.disposeWithMe(
      componentManager.register(
        "MoreStripe",
        teleportVueComponent(MoreStripe, reportId, MoreStripeProps),
        {
          framework: "vue3",
        },
      ),
    );
    this.disposeWithMe(
      componentManager.register(
        "MorePadding",
        teleportVueComponent(MorePadding, reportId, MorePaddingProps),
        {
          framework: "vue3",
        },
      ),
    );
    this.disposeWithMe(
      componentManager.register("PaddingSetting", teleportVueComponent(PaddingSetting, reportId), {
        framework: "vue3",
      }),
    );
  }

  /**
   * register menu items
   */
  private _initMenus(): void {
    this._menuMangerService.mergeMenu({
      [ExtendRibbonPosition.PAGE]: {
        order: 0,
        ["group"]: {
          order: 0,
          [PageBreakOperation.id]: {
            order: 10,
            menuItemFactory: CustomMenuItemPageBreakFactory,
          },
          [PagePaddingOperation.id]: {
            order: 11,
            menuItemFactory: CustomMenuItemPagePaddingFactory,
          },
          [PageOrientationOperation.id]: {
            order: 12,
            menuItemFactory: CustomMenuItemPageOrientationFactory,
          },
          [PageSizeOperation.id]: {
            order: 13,
            menuItemFactory: CustomMenuItemPageSizeFactory,
          },
          [PageScaleOperation.id]: {
            order: 14,
            menuItemFactory: CustomMenuItemPageScaleFactory,
          },
          [PageHeaderOperation.id]: {
            order: 15,
            menuItemFactory: CustomMenuItemPageHeaderFactory,
          },
          [PageOrderOperation.id]: {
            order: 16,
            menuItemFactory: CustomMenuItemPageOrderFactory,
          },
        },
        ["group1"]: {
          order: 1,
          [BackgroundOperation.id]: {
            order: 10,
            menuItemFactory: CustomMenuItemBackgroundFactory,
          },
          [StripeOperation.id]: {
            order: 10,
            menuItemFactory: CustomMenuItemStripeFactory,
          },
        },
      },
    });
  }
}
