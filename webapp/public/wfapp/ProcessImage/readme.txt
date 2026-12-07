流程图组件使用说明
1.实例化流程图对象：
  var processImage =  new ProcessImage('processImageParent', 'processImage', imageData, hotAreaData, isShowHotArea);
  参数说明：
  processImageParent： 渲染流程图的父元素id
  processImage： 渲染的流程图id
  imageData: 流程图数据
  hotAreaData： 区域热点数据（可选参数，默认为[]）
  isShowHotAreaL: 是否显示区域热点（可选参数,默认为false）

2.调用生成流程图方法：
  processImage.generateImage();

3.流程图数据配置示例：(参考调用/coordinate/processInstance(查看流程图位置坐标)接口)
  var imageData = {
    "processGraphicVos": [ //流程图数据
      {
        "activityGraphicVos": [  //各节点数据
          {
            "id": "sid-5DE36ADC-7359-4130-BA25-00EA62BF3B51",  //开始节点
            "name": "",  //节点名称
            "type": "startEvent", //节点类型
            "graphicInfo": {  //节点坐标(以节点左上角定位)和大小
              "x": 81.6875,
              "y": 57,
              "height": 30,
              "width": 30
            },
            "multiInstance": "",  //多实例类型：''(无)，'parallel'(并行)，'sequential'(串行)
            "pass": "notPass"  //节点状态：''(未通过节点)，'passed'(已通过节点)，'passing'（当前节点）
          },
          {
            "id": "sid-B7F89FD2-2741-43AC-AE1B-909B33972DE9",  //结束节点
            "name": "",
            "type": "endEvent",
            "graphicInfo": {
              "x": 239.6875,
              "y": 74,
              "height": 28,
              "width": 28
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-7A023CF4-E232-48D7-85CD-566A9E41C1D7",  //用户任务
            "name": "",
            "type": "userTask",
            "graphicInfo": {
              "x": 354.6875,
              "y": 49,
              "height": 80,
              "width": 100
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-D2988C83-1EB0-473C-A2CF-DD3753A8EB67",  //服务任务
            "name": "",
            "type": "serviceTask",
            "graphicInfo": {
              "x": 572.6875,
              "y": 41,
              "height": 80,
              "width": 100
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-FAC845C5-C72D-43A8-A507-66550845BCAC",  //接收任务
            "name": "",
            "type": "ReceiveTask",
            "graphicInfo": {
              "x": 803.6875,
              "y": 39,
              "height": 80,
              "width": 100
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-64242BB7-2E72-4D68-8345-88AF90E0AE7C",  //子流程
            "name": "子流程",
            "type": "SubProcess",
            "graphicInfo": {
              "x": 45.6875,
              "y": 147,
              "height": 160,
              "width": 200
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-E07988F5-6B19-41D8-95D9-9140A30ADD79", //子流程的事件
            "name": "子流程的事件",
            "type": "EventSubProcess",
            "graphicInfo": {
              "x": 346.6875,
              "y": 187,
              "height": 160,
              "width": 200
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-8CB4F85B-50A9-4127-9C86-E4490A88872D",  //调用活动
            "name": "调用活动",
            "type": "CallActivity",
            "graphicInfo": {
              "x": 691.6875,
              "y": 258,
              "height": 80,
              "width": 100
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-333B135F-AD67-4012-A984-7A9F29E888AC",  //单一网关
            "name": "单一网关",
            "type": "exclusiveGateway",
            "graphicInfo": {
              "x": 876.6875,
              "y": 247,
              "height": 40,
              "width": 40
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-06321CDB-A6C5-4AA1-9A5A-FA9E5E4EE220", //并行网关
            "name": "并行网关",
            "type": "parallelGateway",
            "graphicInfo": {
              "x": 1074.6875,
              "y": 271,
              "height": 40,
              "width": 40
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-604D0B7B-84BC-40D5-AF5B-4132F4C1B0CF", //包含网关
            "name": "包含网关",
            "type": "InclusiveGateway",
            "graphicInfo": {
              "x": 84.6875,
              "y": 429,
              "height": 40,
              "width": 40
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-F1CB8FC6-E979-4C35-A20B-91EB66456683",  //事件网关
            "name": "事件网关",
            "type": "EventGateway",
            "graphicInfo": {
              "x": 309.6875,
              "y": 426,
              "height": 40,
              "width": 40
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-8C029644-F70F-4E25-9B57-FB075FC19536",  //边界出错事件
            "name": "边界出错事件",
            "type": "BoundaryErrorEvent",
            "graphicInfo": {
              "x": 468.6875,
              "y": 435,
              "height": 30,
              "width": 30
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-5AED52F4-24D8-4065-B009-AF729764A16C", //定时事件
            "name": "定时事件",
            "type": "BoundaryTimerEvent",
            "graphicInfo": {
              "x": 599.1875,
              "y": 438.5,
              "height": 31,
              "width": 31
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-D2A75388-4F9E-4BDA-A0DE-380BBACB6983", //消息事件
            "name": "消息事件",
            "type": "BoundaryMessageEvent",
            "graphicInfo": {
              "x": 742.6875,
              "y": 424,
              "height": 30,
              "width": 30
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-D746161E-06A3-4D26-B5BD-E70EF5B50684",  //取消事件
            "name": "取消事件",
            "type": "BoundaryCancelEvent",
            "graphicInfo": {
              "x": 862.6875,
              "y": 434,
              "height": 30,
              "width": 30
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-6C9564ED-002B-4AC5-9721-91C7B7B32D01", //修正事件
            "name": "修正事件",
            "type": "BoundaryCompensationEvent",
            "graphicInfo": {
              "x": 1064.6875,
              "y": 448,
              "height": 30,
              "width": 30
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-13188717-A87A-4142-A9FF-BFF27E34E890", //定时器中间捕获事件
            "name": "定时器中间捕获事件",
            "type": "CatchTimerEvent",
            "graphicInfo": {
              "x": 91.1875,
              "y": 560.5,
              "height": 31,
              "width": 31
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-ACF80AC5-EC74-45DC-9D07-52BDA70AE64D", //信号中间捕获事件
            "name": "信号中间捕获事件",
            "type": "CatchSignalEvent",
            "graphicInfo": {
              "x": 331.6875,
              "y": 559,
              "height": 30,
              "width": 30
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-0DFFE2FC-4076-4831-BF7D-DEC6366BFF9D", //消息中间捕获事件
            "name": "消息中间捕获事件",
            "type": "CatchMessageEvent",
            "graphicInfo": {
              "x": 523.6875,
              "y": 563,
              "height": 30,
              "width": 30
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-BDC074B6-34B7-47E8-A7CC-B238614C08AD", //无触发中间抛出事件
            "name": "无触发中间抛出事件",
            "type": "ThrowNoneEvent",
            "graphicInfo": {
              "x": 716.6875,
              "y": 577,
              "height": 30,
              "width": 30
            },
            "multiInstance": "",
            "pass": "notPass"
          },
          {
            "id": "sid-7F95FF25-2A42-4F08-A7A1-1127DC6406DD", //信号中间抛出事件
            "name": "信号中间抛出事件",
            "type": "ThrowSignalEvent",
            "graphicInfo": {
              "x": 967.6875,
              "y": 575,
              "height": 30,
              "width": 30
            },
            "multiInstance": "",
            "pass": "notPass"
          }
        ],
        "flowGraphicVos": [  //节点之间箭头数据
          'id': 'sid-F72A36E3-2750-4314-AC0A-870080D8AC5A',
            'name': null,
            'graphicInfos': [
              {
                'x': 194,    //箭头开始坐标
                'y': 173
              },
              {
                'x': 239,   //箭头结束坐标
                'y': 173
              }
            ],
            'pass': 'passed',
            'default': false  //是否是默认跳线
          },
        ],
        "textAnnotationGraphicVos": [  //文本关联数据
          {
            "id": "sid-C4D88728-F8FA-4831-85DC-9E11A128BCE1",
            "graphicInfo": {  //坐标(以左上角定位)和大小
              "x": 1135.6875,
              "y": 561,
              "height": 50,
              "width": 100
            },
            "text": "文本关联"  //文本关联内容
          }
        ],
        "associationGraphicVos": [  //连接文本关联数据虚线
          {
            "id": "sid-38F29761-E334-4D5C-968A-F8248B66175F",
            "graphicInfos": [
              {
                "x": 791.6875,  //起始坐标
                "y": 334.5482233502538
              },
              {
                "x": 1135.6875,  //结束坐标
                "y": 586
              }
            ]
          }
        ]
      }
    ],
    "canvasSize": {  //流程图画布大小
      "x": 1281.375,
      "y": 650
    }
  }
}

4.区域热点数据配置示例：
var hotAreaData =[
 {
   'flowNodeId': 'sid-A75CC13A-6847-4EC9-AB18-1E5B930CBAEA', //节点Id
   'ccUsers': [  //节点抄送人
     '超级管理员'
   ],
   'handlers': [  //节点处理人
     '彭帅'
   ],
 },
 {
   'flowNodeId': 'sid-7F8267A0-E64A-4FD8-BE73-F9FAEB020873',
   'handlers': [
     '超级管理员'
   ],
 },
]
