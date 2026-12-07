/*
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-07-29 18:05:14
 * @LastEditors: penghq <penghq@szkingdom.com>
 * @LastEditTime: 2024-07-30 19:24:38
 * @Description:
 * @FilePath: /web/src/projects/admin-workflow-new/workflow-base/components/use-popper.ts
 */
import { ref } from "vue";
import { createPopper } from "@popperjs/core";
import { useZIndex, useDelayedToggle } from "element-plus";
import { onClickOutside } from "@vueuse/core";
export let removePopper;

export function createPopperFn(
  trigger: HTMLElement,
  popperContent: string | HTMLElement,
  popperOptions: Partial<any>,
  triggerEvent = "mouseenter",
  parentNode?: HTMLElement,
) {
  const { nextZIndex } = useZIndex();
  function renderContent(): HTMLDivElement {
    const isLight = popperOptions.mode !== "dark";
    const dom = document.createElement("div");
    dom.className = `el-popper ${popperOptions.class} ${isLight ? "is-light" : "is-dark"}`;
    if (typeof popperContent === "string") {
      dom.innerHTML = popperContent;
    } else {
      dom.appendChild(popperContent);
    }
    dom.style.zIndex = String(nextZIndex());
    (parentNode ?? document.body).appendChild(dom);
    // document.body.appendChild(dom)
    return dom;
  }

  function renderArrow(): HTMLDivElement {
    const arrow = document.createElement("div");
    arrow.className = "el-popper__arrow";
    return arrow;
  }

  function showPopper() {
    popperInstance && popperInstance.update();
  }
  removePopper?.();
  removePopper = () => {
    try {
      popperInstance && popperInstance.destroy();
      // content && document.body.removeChild(content)
      content && content.remove();
      trigger.removeEventListener("mouseenter", showPopper);
      trigger.removeEventListener("mouseleave", removePopper);
      removePopper = undefined;
    } catch (err) {
      console.error(err);
    }
  };

  let popperInstance: any = null;

  // let onOpen = showPopper
  // let onClose = removePopper
  const { onOpen, onClose } = useDelayedToggle({
    showAfter: popperOptions?.showAfter || ref(100),
    hideAfter: ref(200),
    open: showPopper,
    close: removePopper,
    autoClose: ref(0),
  } as any);

  const content = renderContent();
  content.onmouseenter = onOpen;
  // onClickOutside(content, onClose);
  // content.onmouseleave = onClose;

  const arrow = renderArrow();
  content.appendChild(arrow);

  popperInstance = createPopper(trigger, content, {
    modifiers: [
      {
        name: "offset",
        options: {
          offset: [0, 8],
        },
      },
      {
        name: "arrow",
        options: {
          element: arrow,
          padding: 10,
        },
      },
    ],
    ...popperOptions,
  });
  trigger.addEventListener(triggerEvent || "mouseenter", onOpen);
  onClickOutside(trigger, onClose);
  // trigger.addEventListener("mouseleave", onClose);
  return popperInstance;
}
