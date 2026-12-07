import { createElement, filterSameData } from './util';
import Task from './Task';
import StartNode from './StartNode';
import EndNode from './EndNode';
import GateWay from './GateWay';
import SubProcess from './SubProcess';
import MiddleAndBoundaryEvent from './MiddleAndBoundaryEvent';
import Arrow from './Arrow';
import TextAnnotation from './TextAnnotation';
import TextAnnotationLine from './TextAnnotationLine';
import xss from 'xss'

//流程图
export default class ProcessImage {
  //参数说明：渲染流程图的父节点id，渲染的流程图节点id, 流程图数据，区域热点数据,是否显示区域热点
  constructor(parentNodeId, id, processImgData, areaHotData = [], isShowHotArea = false) {
    this.parentNode = document.getElementById(parentNodeId);
    this.processImgData = processImgData;
    this.areaHotData = filterSameData(areaHotData);
    this.id = id;
    this.isShowHotArea = isShowHotArea;
  }

  //生成流程图节点
  getNodes(item, parentSvg, contentNode) {
    const baseInfo = item.graphicInfo; //节点位置坐标和大小
    if (!baseInfo || !item.type) return null; //没有位置坐标和大小信息，直接返回

    switch (item.type.toLowerCase()) {
      case 'startevent': //开始节点
        new StartNode(parentSvg, item).generate();
        break;

      case 'endevent': //结束节点
        new EndNode(parentSvg, item).generate();
        break;

      case 'usertask': //用户任务
      case 'servicetask': //服务任务
      case 'receivetask': //接收任务
        new Task(parentSvg, item, this.areaHotData, contentNode, this.isShowHotArea).generate();
        break;

      case 'exclusivegateway': //单一网关
      case 'parallelgateway': //并行网关
      case 'eventgateway': //事件网关
      case 'inclusivegateway': //排他网关
        new GateWay(parentSvg, item).generate();
        break;

      case 'subprocess': //子流程
      case 'eventsubprocess': //子流程的事件
      case 'callactivity': //调用活动
        new SubProcess(parentSvg, item).generate();
        break;

      case 'catchsignalevent': //信号中间捕获事件
      case 'catchtimerevent': //定时器中间捕获事件
      case 'catchmessageevent': //消息中间捕获事件
      case 'throwsignalevent': //信号中间抛出事件
      case 'thrownoneevent': //无触发中间抛出事件

      case 'boundarytimerevent': //边界定时事件
      case 'boundaryerrorevent': //边界出错事件
      case 'boundarysignalevent': //边界信号事件
      case 'boundarymessageevent': //边界消息事件
      case 'boundarycancelevent': //边界取消事件
      case 'boundarycompensationevent': //边界修正事件
        new MiddleAndBoundaryEvent(parentSvg, item).generate();
        break;
    }
  }

  //生成流程图箭头
  getArrows(item, parentSvg) {
    const baseInfo = item.graphicInfos; //箭头位置坐标
    if (!baseInfo || !baseInfo.length) return; //没有位置坐标，直接返回
    new Arrow(parentSvg, item).generate();
  }

  //生成文本关联节点
  getTextAnnotation(item, parentSvg) {
    const baseInfo = item.graphicInfo; //位置坐标
    if (!baseInfo) return; //没有位置坐标，直接返回
    new TextAnnotation(parentSvg, item).generate();
  }

  //生成为元素关联文本说明的虚线
  getTextAnnotationLine(item, parentSvg) {
    const baseInfo = item.graphicInfos; //位置坐标
    if (!baseInfo) return; //没有位置坐标，直接返回
    new TextAnnotationLine(parentSvg, item).generate();
  }

  //生成流程图
  generateImage() {
    //没有父元素直接返回
    if (!this.parentNode) return null;

    let data = this.processImgData.processGraphicVos;
    if (!data || !data.length) return null;
    data = JSON.parse(xss(JSON.stringify(data)))
    //节点数据
    const nodeData = data[0].activityGraphicVos ? data[0].activityGraphicVos : [];
    //箭头数据
    const arrowData = data[0].flowGraphicVos ? data[0].flowGraphicVos : [];
    //文本关联数据
    const textAnnotationData = data[0].textAnnotationGraphicVos
      ? data[0].textAnnotationGraphicVos
      : [];
    //文本关联虚线数据
    const textAnnotationLineData = data[0].associationGraphicVos
      ? data[0].associationGraphicVos
      : [];

    //画布大小
    const imageContentSize = this.processImgData.canvasSize ? this.processImgData.canvasSize : {};

    //创建content元素
    const height = document.body.clientHeight - 97 + 'px'; //计算流程图区域高度
    const contentNode = createElement('div', this.parentNode, {
      style: `overflow-y: auto; height: ${height}`,
      id: this.id,
    });

    //创建父svg元素
    //流程图宽度如果小于屏幕宽度，则使用屏幕宽度
    const width = document.body.clientWidth;
    const svgWidth = width < imageContentSize.x ? imageContentSize.x : width;
    const attr = {
      width: svgWidth,
      height: imageContentSize.y,
    };
    const parentSvg = createElement('svg', contentNode, attr, true);

    nodeData.forEach(item => {
      this.getNodes(item, parentSvg, contentNode);
    });
    arrowData.forEach(item => {
      this.getArrows(item, parentSvg);
    });
    textAnnotationData.forEach(item => {
      this.getTextAnnotation(item, parentSvg);
    });
    textAnnotationLineData.forEach(item => {
      this.getTextAnnotationLine(item, parentSvg);
    });
  }
}
