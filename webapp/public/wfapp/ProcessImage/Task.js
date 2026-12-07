import { createElement } from "./util";
// import { formatRunMsg } from '@/utils/utils';

//人工任务、服务任务、接收任务
export default class Task {
  //参数说明：父节点， 数据，区域热点数据，区域热点父节点， 是否显示区域热点
  constructor(parentNode, data, hotAreaData, hotAreaParentNode, isShowHotArea) {
    this.parentNode = parentNode;
    this.data = data;
    this.hotAreaData = hotAreaData;
    this.hotAreaParentNode = hotAreaParentNode;
    this.isShowHotArea = isShowHotArea;
    this.baseInfo = this.data.graphicInfo; //节点位置坐标和大小
    this.centerX = this.baseInfo.x + this.baseInfo.width / 2; //节点中心X坐标
    this.centerY = this.baseInfo.y + this.baseInfo.height / 2; //节点中心Y坐标
    this.fillColor =
      this.data.pass === "passed"
        ? "#F2F9EC"
        : this.data.pass === "passing"
        ? "#EFFBFF"
        : "#FFF4DF";
    this.strokeColor =
      this.data.pass === "passed"
        ? "#67C23A"
        : this.data.pass === "passing"
        ? "#00ABEE"
        : "#F4E4CB";

    //驳回和退回节点使用其他配色
    const taskStatusList = this.data.taskStatusList;
    if (
      taskStatusList &&
      taskStatusList.length &&
      ["rejected", "rollbacked"].includes(taskStatusList[taskStatusList.length - 1])
    ) {
      this.fillColor = "#FFEFF3";
      this.strokeColor = "#EF4872";
    }
  }

  //获取任务图标
  getIcon(parentNode) {
    switch (this.data.type.toLowerCase()) {
      case "usertask": {
        //人工任务
        const svgAttr = {
          x: this.centerX - 7,
          y: this.centerY - 27,
        };
        const svg = createElement("svg", parentNode, svgAttr, true);
        const gAttr = {
          transform: "translate(-273.000000, -353.000000)",
          fill: "#000000",
        };
        const g = createElement("g", svg, gAttr, true);
        const pathAttr = {
          d: "M280.51676,363.909091 C277.85169,363.924937 275.561041,362.032431 275.087709,359.423577 C274.614377,356.814723 276.095454,354.245133 278.598001,353.333411 C281.100547,352.421688 283.899739,353.431898 285.232346,355.727703 C285.731339,356.551005 285.996631,357.493458 286,358.454799 C286,361.467066 283.54507,363.909091 280.51676,363.909091 Z M284.027691,365.934126 C286.149539,366.672281 287.676765,368.52747 287.983088,370.73892 C288.005637,370.996277 288.005637,371.255091 287.983088,371.512448 C287.983088,371.906971 287.825236,372.285336 287.544259,372.564306 C287.263281,372.843276 286.882194,373 286.484831,373 L274.49878,373 C273.671316,373 273.000524,372.334 273.000524,371.512448 C272.979273,369.915444 273.605556,368.377004 274.738501,367.243172 C275.508072,366.513049 276.459614,365.999601 277.495293,365.75562 C277.983519,365.623757 278.487593,365.558695 278.993549,365.562238 L281.990062,365.562238 C282.496099,365.557369 283.000355,365.622454 283.488319,365.75562 C283.67183,365.803407 283.852003,365.863036 284.027691,365.934126 Z",
        };
        createElement("path", g, pathAttr, true);
        break;
      }
      case "servicetask": {
        //服务任务
        const svgAttr = {
          x: this.centerX - 9,
          y: this.centerY - 23,
        };
        const svg = createElement("svg", parentNode, svgAttr, true);
        const pathAttr = {
          d: "M 8,1 7.5,2.875 c 0,0 -0.02438,0.250763 -0.40625,0.4375 C 7.05724,3.330353 7.04387,3.358818 7,3.375 6.6676654,3.4929791 6.3336971,3.6092802 6.03125,3.78125 6.02349,3.78566 6.007733,3.77681 6,3.78125 5.8811373,3.761018 5.8125,3.71875 5.8125,3.71875 l -1.6875,-1 -1.40625,1.4375 0.96875,1.65625 c 0,0 0.065705,0.068637 0.09375,0.1875 0.002,0.00849 -0.00169,0.022138 0,0.03125 C 3.6092802,6.3336971 3.4929791,6.6676654 3.375,7 3.3629836,7.0338489 3.3239228,7.0596246 3.3125,7.09375 3.125763,7.4756184 2.875,7.5 2.875,7.5 L 1,8 l 0,2 1.875,0.5 c 0,0 0.250763,0.02438 0.4375,0.40625 0.017853,0.03651 0.046318,0.04988 0.0625,0.09375 0.1129372,0.318132 0.2124732,0.646641 0.375,0.9375 -0.00302,0.215512 -0.09375,0.34375 -0.09375,0.34375 L 2.6875,13.9375 4.09375,15.34375 5.78125,14.375 c 0,0 0.1229911,-0.09744 0.34375,-0.09375 0.2720511,0.147787 0.5795915,0.23888 0.875,0.34375 0.033849,0.01202 0.059625,0.05108 0.09375,0.0625 C 7.4756199,14.874237 7.5,15.125 7.5,15.125 L 8,17 l 2,0 0.5,-1.875 c 0,0 0.02438,-0.250763 0.40625,-0.4375 0.03651,-0.01785 0.04988,-0.04632 0.09375,-0.0625 0.332335,-0.117979 0.666303,-0.23428 0.96875,-0.40625 0.177303,0.0173 0.28125,0.09375 0.28125,0.09375 l 1.65625,0.96875 1.40625,-1.40625 -0.96875,-1.65625 c 0,0 -0.07645,-0.103947 -0.09375,-0.28125 0.162527,-0.290859 0.262063,-0.619368 0.375,-0.9375 0.01618,-0.04387 0.04465,-0.05724 0.0625,-0.09375 C 14.874237,10.52438 15.125,10.5 15.125,10.5 L 17,10 17,8 15.125,7.5 c 0,0 -0.250763,-0.024382 -0.4375,-0.40625 C 14.669647,7.0572406 14.641181,7.0438697 14.625,7 14.55912,6.8144282 14.520616,6.6141566 14.4375,6.4375 c -0.224363,-0.4866 0,-0.71875 0,-0.71875 L 15.40625,4.0625 14,2.625 l -1.65625,1 c 0,0 -0.253337,0.1695664 -0.71875,-0.03125 l -0.03125,0 C 11.405359,3.5035185 11.198648,3.4455201 11,3.375 10.95613,3.3588185 10.942759,3.3303534 10.90625,3.3125 10.524382,3.125763 10.5,2.875 10.5,2.875 L 10,1 8,1 z m 1,5 c 1.656854,0 3,1.3431458 3,3 0,1.656854 -1.343146,3 -3,3 C 7.3431458,12 6,10.656854 6,9 6,7.3431458 7.3431458,6 9,6 z",
          fill: "#72a7d0",
        };
        createElement("path", svg, pathAttr, true);
        break;
      }
      case "receivetask": {
        //接收任务
        const svgAttr = {
          x: this.centerX - 9,
          y: this.centerY - 23,
        };
        const svg = createElement("svg", parentNode, svgAttr, true);
        const pathAttr = {
          d: "m 0.5,2.5 0,13 17,0 0,-13 z M 2,4 6.5,8.5 2,13 z M 4,4 14,4 9,9 z m 12,0 0,9 -4.5,-4.5 z M 7.5,9.5 9,11 10.5,9.5 15,14 3,14 z",
          fill: "#16964d",
        };
        createElement("path", svg, pathAttr, true);
        break;
      }
      default:
        return null;
    }
  }

  //创建区域热点
  showHotArea(event, info) {
    const style = `z-index: 1000;
      position: fixed;
      line-height: normal;
      top: ${event.clientY + 15}px;
      left: ${event.clientX + 5}px;
      max-width: 250px;
      background: #ECECEE;
      border: 1px solid rgb(218, 211, 211);
      padding: 4px;
      font-size: 12px`;
    const hotArea = createElement("div", this.hotAreaParentNode, { style, id: "hotArea" });

    if (info.handlers && info.handlers.length) {
      const span = createElement("span", hotArea);
      // span.innerHTML = `${formatRunMsg('handler')}：${info.handlers.join('，')}`;
      span.innerHTML = `handlers文案`;
    }
    createElement("br", hotArea);
    if (info.ccUsers && info.ccUsers.length) {
      const span = createElement("span", hotArea);
      // span.innerHTML = `${formatRunMsg('copyUser')}：${info.ccUsers.join('，')}`;
      span.innerHTML = `ccuser 文案`;
    }
  }

  //删除区域热点
  deleteHotArea() {
    const hotArea = document.getElementById("hotArea");
    if (hotArea) {
      hotArea.parentNode.removeChild(hotArea);
    }
  }

  //显示区域热点
  onMouseOver(event) {
    if (this.isShowHotArea) return; //查看流程图不显示区域热点

    const info = this.hotAreaData[this.data.id];
    // 只处理用户任务节点
    if (!this.data.type || this.data.type.toLowerCase() !== "usertask" || !info) return;

    const hasHandler = info.handlers && info.handlers.length;
    const hasCcUser = info.ccUsers && info.ccUsers.length;
    //当处理人和抄送人都没有时不显示区域热点
    if (!hasHandler && !hasCcUser) return;

    this.showHotArea(event, info);
    this.changeMouseStyle(true);
  }

  //不显示区域热点图
  onMouseOut() {
    this.deleteHotArea();
    this.changeMouseStyle(false);
  }

  //更改鼠标样式
  changeMouseStyle(mouseOver) {
    const taskArea = document.getElementById(this.data.id);
    if (taskArea) {
      taskArea.style.cursor = mouseOver ? "pointer" : "";
    }
  }

  generate() {
    const gAttr = { id: this.data.id };
    const g = createElement("g", this.parentNode, gAttr, true);
    g.addEventListener("mouseover", this.onMouseOver.bind(this));
    g.addEventListener("mouseout", this.onMouseOut.bind(this));

    const rectAttr = {
      x: this.baseInfo.x,
      y: this.baseInfo.y,
      width: this.baseInfo.width,
      height: this.baseInfo.height,
      "stroke-width": 2,
      stroke: this.strokeColor,
      fill: this.fillColor,
      rx: 15,
      ry: 15,
    };
    createElement("rect", g, rectAttr, true);

    //任务图标
    this.getIcon(g);

    //任务说明
    const foreignObjectAttr = {
      width: this.baseInfo.width,
      height: this.baseInfo.height / 2,
      x: this.baseInfo.x,
      y: this.centerY,
    };
    const foreignObject = createElement("foreignObject", g, foreignObjectAttr, true);
    const pAttr = {
      style: "font-size: 12px; margin: 0; text-align: center",
    };
    const p = createElement("p", foreignObject, pAttr);
    p.innerHTML = this.data.name;

    //如果区域热点数据里有taskName,则显示区域热点数据里的taskName
    if (this.hotAreaData[this.data.id] && this.hotAreaData[this.data.id].taskName) {
      p.innerHTML = this.hotAreaData[this.data.id].taskName;
    }

    //多实例图标
    if (this.data.multiInstance === "parallel") {
      const parallelSvgAttr = {
        x: this.centerX - 3,
        y: this.baseInfo.y + this.baseInfo.height - 10,
      };
      const parallelSvg = createElement("svg", g, parallelSvgAttr, true);
      const parallelPathAttr = {
        d: "M1 0 v8 M5 0 v8 M9 0 v8",
        "stroke-width": 2,
        fill: "none",
        stroke: this.strokeColor,
      };
      createElement("path", parallelSvg, parallelPathAttr, true);
    }

    if (this.data.multiInstance === "sequential") {
      const sequentialSvgAttr = {
        x: this.centerX - 4,
        y: this.baseInfo.y + this.baseInfo.height - 12,
      };
      const sequentialSvg = createElement("svg", g, sequentialSvgAttr, true);
      const sequentialPathAttr = {
        d: "M0 1 h10 M0 5 h10 M0 9 h10",
        "stroke-width": 2,
        fill: "none",
        stroke: this.strokeColor,
      };
      createElement("path", sequentialSvg, sequentialPathAttr, true);
    }
  }
}
