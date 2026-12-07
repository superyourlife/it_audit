import { createElement } from './util';

//子流程、子流程的事件、调用活动
export default class SubProcess {
  //参数说明：父节点，数据
  constructor(parentNode, data) {
    this.parentNode = parentNode;
    this.data = data;
  }

  generate() {
    const baseInfo = this.data.graphicInfo; //位置坐标
    const strokeColor =
      this.data.pass === 'passed'
        ? '#67C23A'
        : this.data.pass === 'passing'
        ? '#00ABEE'
        : '#F4E4CB';
    const fillColor =
      this.data.pass === 'passed'
        ? '#F2F9EC'
        : this.data.pass === 'passing'
        ? '#EFFBFF'
        : '#FFF4DF';

    const isEvent = this.data.type.toLowerCase() === 'eventsubprocess'; //是子流程的事件
    const isCallActivity = this.data.type.toLowerCase() === 'callactivity'; //是调用活动

    const rectAttr = {
      x: baseInfo.x,
      y: baseInfo.y,
      width: baseInfo.width,
      height: baseInfo.height,
      stroke: strokeColor,
      rx: 15,
      ry: 15,
      'stroke-dasharray': isEvent ? '2 2' : '',
      'stroke-width': isCallActivity ? 4 : 2,
      fill: isCallActivity ? fillColor : 'none',
    };
    createElement('rect', this.parentNode, rectAttr, true);

    if (isCallActivity) {
      const textAttr = {
        x: baseInfo.x + baseInfo.width / 2,
        y: baseInfo.y + baseInfo.height / 2,
        fill: '#000',
        'text-anchor': 'middle',
        'font-size': 12,
      };
      const text = createElement('text', this.parentNode, textAttr, true);
      text.innerHTML = this.data.name;
    } else {
      const textAttr = {
        x: baseInfo.x + 5,
        y: baseInfo.y + 18,
        fill: '#000',
        'font-size': 12,
      };
      const text = createElement('text', this.parentNode, textAttr, true);
      text.innerHTML = this.data.name;
    }
  }
}
