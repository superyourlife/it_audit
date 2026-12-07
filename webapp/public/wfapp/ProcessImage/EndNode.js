import { createElement } from './util';

//结束节点
export default class EndNode {
  //参数说明：父节点，数据
  constructor(parentNode, data) {
    this.parentNode = parentNode;
    this.data = data;
  }

  generate() {
    const baseInfo = this.data.graphicInfo; //节点位置坐标和大小
    const centerX = baseInfo.x + baseInfo.width / 2; //节点中心X坐标
    const centerY = baseInfo.y + baseInfo.height / 2; //节点中心Y坐标
    const strokeColor =
      this.data.pass === 'passed'
        ? '#67C23A'
        : this.data.pass === 'passing'
        ? '#FF3D71'
        : '#EDEDEF';

    const ellipseAttr = {
      cx: centerX,
      cy: centerY,
      rx: baseInfo.width / 2,
      ry: baseInfo.height / 2,
      stroke: strokeColor,
      'stroke-width': 4,
      fill: 'none',
    };
    createElement('ellipse', this.parentNode, ellipseAttr, true);
  }
}
