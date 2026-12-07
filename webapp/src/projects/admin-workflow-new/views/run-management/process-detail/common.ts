/**
 * 接口请求回来数据中的processGraphicVos，描述流程图数据字段processGraphicVos处理成渲染流程图所需格式
 * @param obj data.processGraphicVos[0]
 * @returns { nodes, edges }
 */
export function setGraphData(obj: any) {
  // const typeMapList = {
  //   passing: "#0288f0", // 运行中
  //   passed: "#1fac65", // 通过
  //   notPass: "#f38c31", // 不通过
  // };
  const nodes = obj.activityGraphicVos.map((item) => {
    let status = item.pass;
    const length = item.commentTypeList?.length;
    // passed状态且commentTypeList中的最后一个元素存在rollback_字符串时候为rollback（退回/驳回）
    // 默认文案为'退回/驳回'，如需修改文案，可在data中设置tagText
    if (
      item.pass === "passed" &&
      length > 0 &&
      item.commentTypeList[length - 1].indexOf("rollback_") !== -1
    ) {
      status = "rollback";
    }
    const diagram = JSON.parse(item.diagram);
    return {
      position: diagram.position,
      id: diagram.id,
      data: { ...diagram.data, status },
      ports: diagram.ports,
    };
  });
  const edges = obj.flowGraphicVos.map((item) => {
    const diagram = JSON.parse(item.diagram);
    return {
      source: diagram.source,
      target: diagram.target,
      id: diagram.id,
      status: item.pass,
      label: diagram.data?.label ?? "",
    };
  });

  return { nodes, edges };
}
