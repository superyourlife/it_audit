import { createElement } from './util';

//网关节点
export default class GateWay {
  //参数说明：父节点，数据
  constructor(parentNode, data) {
    this.parentNode = parentNode;
    this.data = data;
  }

  //网关图标
  getIcon(parentNode) {
    switch (this.data.type.toLowerCase()) {
      case 'parallelgateway': {
        //并行网关
        const pathAttr = {
          d: 'M11.25 20.5 L30.25 20.5 M20.5 11.25 L20.5 30.25',
          fill: 'none',
          stroke: '#000',
          'stroke-width': 3,
        };
        createElement('path', parentNode, pathAttr, true);
        break;
      }
      case 'eventgateway': {
        //事件网关
        const circleAttr = {
          cx: 20.5,
          cy: 20.5,
          r: 12,
          stroke: '#000',
          fill: 'none',
          'stroke-width': 1,
        };
        createElement('circle', parentNode, circleAttr, true);
        const pathAttr = {
          d:
            'M11.25 18.5  L11.25 22.5  L18.5 22.5  L18.5 29.25  L22.5 29.25  L22.5 22.5  L29.25 22.5  L29.25 18.5  L22.5 18.5  L22.5 11.25  L18.5 11.25  L18.5 18.5  z',
          fill: 'none',
          stroke: '#000',
          'stroke-width': 1,
        };
        createElement('path', parentNode, pathAttr, true);
        break;
      }
      case 'inclusivegateway': {
        //包含网关
        const circleAttr = {
          cx: 20.5,
          cy: 20.5,
          r: 9.75,
          stroke: '#000',
          fill: 'none',
          'stroke-width': 2.5,
        };
        createElement('circle', parentNode, circleAttr, true);
        break;
      }
      case 'exclusivegateway': //单一网关
      default:
        return null;
    }
  }

  generate() {
    const baseInfo = this.data.graphicInfo; //位置坐标
    const color = this.data.pass === 'passed' ? '#67C23A' : '#F4E4CB'; //边框颜色

    //菱形轨迹
    const x = baseInfo.x,
      y = baseInfo.y,
      w = baseInfo.width,
      h = baseInfo.height;
    const points = `${x + w / 2},${y} ${x + w},${y + h / 2} ${x + w / 2},${y + h} ${x},${y +
      h / 2}`;

    const polygonAttr = {
      points: points,
      fill: 'none',
      stroke: color,
      'stroke-width': 2,
    };
    createElement('polygon', this.parentNode, polygonAttr, true);
    const svgAttr = { x, y };
    const svg = createElement('svg', this.parentNode, svgAttr, true);
    this.getIcon(svg);

    //网关name
    const foreignObjectAttr = {
      width: this.data.name.length * 12,
      height: baseInfo.height,
      x: baseInfo.x + baseInfo.width - 6,
      y: baseInfo.y + baseInfo.height / 2 + 6,
    };
    const foreignObject = createElement('foreignObject', this.parentNode, foreignObjectAttr, true);
    const pAttr = {
      style: 'font-size: 12px;',
    };
    const p = createElement('p', foreignObject, pAttr);
    p.innerHTML = this.data.name;
  }
}
