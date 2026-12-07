export const useTemplateSelect = (props, hasGraphData: any = ref(false) )=> {
  const tSelectVisible = ref(false);

  tSelectVisible.value = !hasGraphData.value && props.showTemplateSelect

  function setTSelectVisible(visible) {
    tSelectVisible.value = visible
  }
  return {
    tSelectVisible,
    setTSelectVisible
  }
}