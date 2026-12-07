import { createElement } from './util';

//中间事件、边界事件
export default class MiddleAndBoundaryEvent {
  //参数说明：父节点，数据
  constructor(parentNode, data) {
    this.parentNode = parentNode;
    this.data = data;
  }

  //获取图标
  getIcon(parentNode) {
    switch (this.data.type.toLowerCase()) {
      case 'catchsignalevent': //信号中间捕获事件
      case 'boundarysignalevent': {
        //边界信号事件
        const pathAttr = {
          d:
            ' M7.7124971 20.247342  L22.333334 20.247342  L15.022915000000001 7.575951200000001  L7.7124971 20.247342  z',
          stroke: '#585858',
          fill: 'none',
          'stroke-width': 1.4,
          'stroke-miterlimit': 4,
        };
        createElement('path', parentNode, pathAttr, true);
        break;
      }
      case 'catchtimerevent': //定时器中间捕获事件
      case 'boundarytimerevent': {
        //边界定时事件
        const pathAttr = {
          d:
            'M 10 0 C 4.4771525 0 0 4.4771525 0 10 C 0 15.522847 4.4771525 20 10 20 C 15.522847 20 20 15.522847 20 10 C 20 4.4771525 15.522847 1.1842379e-15 10 0 z M 9.09375 1.03125 C 9.2292164 1.0174926 9.362825 1.0389311 9.5 1.03125 L 9.5 3.5 L 10.5 3.5 L 10.5 1.03125 C 15.063526 1.2867831 18.713217 4.9364738 18.96875 9.5 L 16.5 9.5 L 16.5 10.5 L 18.96875 10.5 C 18.713217 15.063526 15.063526 18.713217 10.5 18.96875 L 10.5 16.5 L 9.5 16.5 L 9.5 18.96875 C 4.9364738 18.713217 1.2867831 15.063526 1.03125 10.5 L 3.5 10.5 L 3.5 9.5 L 1.03125 9.5 C 1.279102 5.0736488 4.7225326 1.4751713 9.09375 1.03125 z M 9.5 5 L 9.5 8.0625 C 8.6373007 8.2844627 8 9.0680195 8 10 C 8 11.104569 8.8954305 12 10 12 C 10.931981 12 11.715537 11.362699 11.9375 10.5 L 14 10.5 L 14 9.5 L 11.9375 9.5 C 11.756642 8.7970599 11.20294 8.2433585 10.5 8.0625 L 10.5 5 L 9.5 5 z',
          stroke: '#585858',
          fill: 'none',
          transform: 'translate(5.5,5.5)',
        };
        createElement('path', parentNode, pathAttr, true);
        break;
      }
      case 'catchmessageevent': //消息中间捕获事件
      case 'boundarymessageevent': {
        //边界消息事件
        const pathAttr = {
          d:
            'M0 2  L8 10  L16 2  L0 2  z M0 4  L0 12  L4 8  L0 4  z M16 4  L12 8  L16 12  L16 4  z M5 9  L0 14  L16 14  L11 9  L8 12  L5 9  z',
          stroke: 'none',
          fill: '#585858',
          transform: 'translate(7,7)',
          'stroke-width': 1,
        };
        createElement('path', parentNode, pathAttr, true);
        break;
      }
      case 'throwsignalevent': {
        //信号中间抛出事件
        const pathAttr = {
          d:
            'M7.7124971 20.247342  L22.333334 20.247342  L15.022915000000001 7.575951200000001  L7.7124971 20.247342  z',
          stroke: '#585858',
          fill: '#585858',
          'stroke-miterlimit': 4,
          'stroke-width': 1.4,
        };
        createElement('path', parentNode, pathAttr, true);
        break;
      }
      case 'boundaryerrorevent': {
        //边界出错事件
        const pathAttr = {
          d:
            'M21.820839 10.171502  L18.36734 23.58992  L12.541380000000002 13.281818999999999  L8.338651200000001 19.071607  L12.048949000000002 5.832305699999999  L17.996148000000005 15.132659  L21.820839 10.171502 z',
          stroke: '#585858',
          fill: '#fff',
          'stroke-width': 1.5,
          'stroke-linecap': 'butt',
          'stroke-linejoin': 'miter',
          'stroke-miterlimit': 10,
        };
        createElement('path', parentNode, pathAttr, true);
        break;
      }
      case 'boundarycancelevent': {
        //边界取消事件
        const pathAttr = {
          d:
            'M6.283910500000001 9.27369  L9.151395 6.4062062  L14.886362000000002 12.141174  L20.621331 6.4062056  L23.488814 9.273689  L17.753846 15.008657  L23.488815 20.743626  L20.621331 23.611111  L14.886362000000002 17.876142  L9.151394 23.611109  L6.283911000000001 20.743625  L12.018878 15.008658  L6.283910500000001 9.27369  z',
          stroke: '#585858',
          fill: '#fff',
          'stroke-width': 1.7,
        };
        createElement('path', parentNode, pathAttr, true);
        break;
      }
      case 'boundarycompensationevent': {
        //边界修正事件
        const polygonAttr1 = {
          stroke: '#585858',
          fill: '#fff',
          'stroke-width': 1.4,
          points: '14 8 14 22 7 15',
          'stroke-linecap': 'butt',
          'stroke-linejoin': 'miter',
          'stroke-miterlimit': 10,
        };
        createElement('polygon', parentNode, polygonAttr1, true);
        const polygonAttr2 = {
          stroke: '#585858',
          fill: '#fff',
          'stroke-width': 1.4,
          points: '21 8 21 22 14 15',
          'stroke-linecap': 'butt',
          'stroke-linejoin': 'miter',
          'stroke-miterlimit': 10,
        };
        createElement('polygon', parentNode, polygonAttr2, true);
        break;
      }
      case 'thrownoneevent': //无触发中间抛出事件
      default:
        return null;
    }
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
        : '#F4E4CB';

    const circleAttr1 = {
      cx: centerX,
      cy: centerY,
      r: baseInfo.width / 2,
      stroke: strokeColor,
      'stroke-width': 2,
      fill: '#fff',
    };
    createElement('circle', this.parentNode, circleAttr1, true);
    const circleAttr2 = {
      cx: centerX,
      cy: centerY,
      r: baseInfo.width / 2 - 3,
      stroke: '#585858',
      'stroke-width': 1,
      fill: '#fff',
    };
    createElement('circle', this.parentNode, circleAttr2, true);
    const svgAttr = { x: baseInfo.x, y: baseInfo.y };
    const svg = createElement('svg', this.parentNode, svgAttr, true);
    this.getIcon(svg);

    //节点name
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
