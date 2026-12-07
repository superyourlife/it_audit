export function useTooltip() {
  const tooltipState = reactive<any>({
    tooltip: false,
    tooltipRef: "",
    tips: "",
  });

  const show = (target, tips) => {
    tooltipState.tips = tips;
    tooltipState.tooltipRef = target;
    tooltipState.tooltip = true;
  };

  const hide = () => {
    tooltipState.tooltip = false;
    tooltipState.tooltipRef = null;
  };

  const handleMouseenter = (e, tip?) => {
    if (tip) {
      show(e.target, tip);
    } else {
      if (e.target.scrollWidth > e.target.clientWidth) {
        show(e.target, e.target.innerText);
      }
    }
  };
  const handleMouseleave = () => {
    hide();
  };

  const renderSingletonToolTip = (
    props = {
      placement: "bottom",
    }
  ) => {
    return (
      tooltipState.tooltip && (
        <kui-tooltip
          v-model:visible={tooltipState.tooltip}
          content={tooltipState.tips}
          virtual-triggering
          manual={true}
          virtual-ref={tooltipState.tooltipRef}
          {...props}
        />
      )
    );
  };

  const ToolTip = defineComponent({
    props: ["tip"],
    setup(props, { slots }) {
      return () => {
        return (
          <div
            class="label"
            onMouseenter={(e) => handleMouseenter(e, props.tip)}
            onMouseleave={handleMouseleave}
          >
            {slots.default?.()}
          </div>
        );
      };
    },
  });

  return {
    tooltipState,
    handleMouseenter,
    handleMouseleave,
    renderSingletonToolTip,
    ToolTip,
  };
}
