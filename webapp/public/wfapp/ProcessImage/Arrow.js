import { createElement } from './util';

//箭头
export default class Arrow {
  //参数说明：父节点，数据
  constructor(parentNode, data) {
    this.parentNode = parentNode;
    this.data = data;
  }

  generate() {
    const baseInfo = this.data.graphicInfos; //箭头位置坐标
    const start = baseInfo[0];
    const color = this.data.pass === 'passed' ? '#67C23A' : '#ECECEE'; //填充颜色

    //计算箭头路径轨迹
    let path = '';
    baseInfo.map(item => {
      path += `${item.x},${item.y} `;
    });

    //计算文字旋转角度（按第一条线的角度旋转）
    let angle = 0;
    let anchor = 'start'; //文字定位坐标默认为start
    let anchorX = start.x + 5;
    if (this.data.name) {
      const second = baseInfo[1];
      //计算直角三角形的斜边
      const xie = Math.sqrt(Math.pow(start.x - second.x, 2) + Math.pow(start.y - second.y, 2));
      //计算第一条线的旋转角度
      angle = Math.atan((second.y - start.y) / (second.x - start.x)) / (Math.PI / 180);
      const angleSin = Math.asin((second.x - start.x) / xie) / (Math.PI / 180);

      //如果angleSin>90或<-90,需要调整旋转角度和文字定位坐标
      if (angleSin < 0) {
        anchor = 'end';
        anchorX -= 8;
      }
    }

    //箭头前面的三角形
    const defs = createElement('defs', this.parentNode, {}, true);
    const markerAttr = {
      id: this.data.id,
      markerWidth: 10,
      markerHeight: 10,
      refX: 4,
      refY: 2,
      orient: 'auto',
      markerUnits: 'strokeWidth',
    };
    const marker = createElement('marker', defs, markerAttr, true);
    const pathAttr = {
      d: 'M0,0 L0,4 L4,2 Z',
      fill: this.data.pass === 'passed' ? '#67C23A' : '#ECECEE',
    };
    createElement('path', marker, pathAttr, true);

    //箭头的线
    const polylineAttr = {
      points: path,
      stroke: color,
      fill: 'none',
      'stroke-width': 2,
      'marker-end': `url(#${this.data.id})`,
    };
    createElement('polyline', this.parentNode, polylineAttr, true);

    //箭头上的文本
    if (this.data.name) {
      const textAttr = {
        x: anchorX,
        y: start.y - 5,
        'font-size': 12,
        'text-anchor': anchor,
        transform: `rotate(${angle},${start.x},${start.y})`,
      };
      const text = createElement('text', this.parentNode, textAttr, true);
      text.innerHTML = this.data.name;
    }
  }
}
