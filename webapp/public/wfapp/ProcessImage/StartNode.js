import { createElement } from "./util";
// import { formatRunMsg } from '@/utils/utils';

//开始节点
export default class StartNode {
  //参数说明：父节点，数据
  constructor(parentNode, data) {
    this.parentNode = parentNode;
    this.data = data;
  }

  generate() {
    const baseInfo = this.data.graphicInfo; //节点位置坐标和大小
    const centerX = baseInfo.x + baseInfo.width / 2; //节点中心X坐标
    const centerY = baseInfo.y + baseInfo.height / 2; //节点中心Y坐标
    let fillColor =
      this.data.pass === "passed"
        ? "#67C23A"
        : this.data.pass === "passing"
        ? "#EFFBFF"
        : "#FFF4DF";
    let strokeColor =
      this.data.pass === "passed"
        ? "#67C23A"
        : this.data.pass === "passing"
        ? "#00ABEE"
        : "#F4E4CB";
    const textColor = this.data.pass === "passed" ? "#fff" : "#000";

    //驳回节点使用其他配色
    if (this.data.taskStatusList && this.data.taskStatusList.length) {
      fillColor = "#FFEFF3";
      strokeColor = "#EF4872";
    }

    const ellipseAttr = {
      cx: centerX,
      cy: centerY,
      rx: baseInfo.width / 2,
      ry: baseInfo.height / 2,
      stroke: strokeColor,
      "stroke-width": 2,
      fill: fillColor,
    };
    createElement("ellipse", this.parentNode, ellipseAttr, true);
    const textAttr = {
      x: centerX,
      y: centerY,
      fill: textColor,
      "text-anchor": "middle",
      "dominant-baseline": "middle",
      "font-size": 12,
    };
    const text = createElement("text", this.parentNode, textAttr, true);
    // text.innerHTML = formatRunMsg('start');
    text.innerHTML = "开始";
  }
}
