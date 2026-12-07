export function useTooltip() {
  const tooltipState = reactive<any>({
    tooltip: false,
    tooltipRef: "",
    tips: "",
  });

  const handleMouseenter = (e) => {
    if (e.target.scrollWidth > e.target.clientWidth) {
      tooltipState.tooltipRef = e.target;
      tooltipState.tips = e.target.innerText;
      tooltipState.tooltip = true;
    }
  };
  const handleMouseleave = () => {
    tooltipState.tooltip = false;
    tooltipState.tooltipRef = null;
  };

  const renderToolTip = () => {
    return (
      <kui-tooltip
        v-model:visible={tooltipState.tooltip}
        content={tooltipState.tips}
        virtual-triggering
        manual={true}
        placement="top"
        virtual-ref={tooltipState.tooltipRef}
      ></kui-tooltip>
    );
  };

  return {
    tooltipState,
    handleMouseenter,
    handleMouseleave,
    renderToolTip,
  };
}
