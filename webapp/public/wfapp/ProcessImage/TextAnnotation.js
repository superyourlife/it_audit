import { createElement } from './util';

//文本关联
export default class TextAnnotation {
  //参数说明：父节点，数据
  constructor(parentNode, data) {
    this.parentNode = parentNode;
    this.data = data;
  }

  generate() {
    const baseInfo = this.data.graphicInfo; //位置坐标
    //文本关联框轨迹
    const x = baseInfo.x,
      y = baseInfo.y,
      w = baseInfo.width,
      h = baseInfo.height;
    const path = `M${x + 19},${y} ${x},${y} ${x},${y + h} ${x + 19},${y + h}`;

    const pathAttr = {
      d: path,
      stroke: '#585858',
      fill: 'none',
      'stroke-width': 2,
    };
    createElement('path', this.parentNode, pathAttr, true);

    const foreignObjectAttr = { width: w, height: h, x: x + 5, y };
    const foreignObject = createElement('foreignObject', this.parentNode, foreignObjectAttr, true);
    const divAttr = {
      style: `font-size: 12px; height: ${h}px; word-break:break-all; 
      word-wrap: break-word; display: flex; align-items: center`,
    };
    const div = createElement('div', foreignObject, divAttr);
    div.innerHTML = this.data.text;
  }
}
