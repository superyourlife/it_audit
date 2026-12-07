import { createElement } from './util';

//文本关联虚线
export default class TextAnnotationLine {
  //参数说明：父节点，数据
  constructor(parentNode, data) {
    this.parentNode = parentNode;
    this.data = data;
  }

  generate() {
    const baseInfo = this.data.graphicInfos; //位置坐标
    const color = this.data.pass === 'passed' ? '#67C23A' : '#ECECEE'; //填充颜色
    let path = '';
    baseInfo.map(item => {
      path += `${item.x},${item.y} `;
    });

    const polylineAttr = {
      points: path,
      stroke: color,
      fill: 'none',
      'stroke-width': 2,
      'stroke-dasharray': '4 4',
    };
    createElement('polyline', this.parentNode, polylineAttr, true);
  }
}
