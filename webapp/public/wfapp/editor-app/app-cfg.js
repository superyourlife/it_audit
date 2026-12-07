/*
 * Activiti Modeler component part of the Activiti project
 * Copyright 2005-2014 Alfresco Software, Ltd. All rights reserved.
 *
 * This library is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 2.1 of the License, or (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.

 * You should have received a copy of the GNU Lesser General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301  USA
 */
"use strict";
var ACTIVITI = ACTIVITI || {};

//生产环境下,配置后端的url,缓存中存在则从缓存中读取,不存在则自己配置
var baseURI = "";

//如果缓存中存在baseUrl,优先从缓存读取baseUrl
if (window.localStorage.getItem("workflowBaseUrl")) {
  baseURI = window.localStorage.getItem("workflowBaseUrl");
}

var frontURI = window.location.href; // 前端url自动获取,使用window.location.href
frontURI = splitUrl(frontURI);
baseURI = baseURI ? baseURI : window.location.origin; //若未配置后端数据请求url，默认使用window.location.origin

// baseURI = 'http://localhost:8000/'; //测试环境

//读取缓存中的国际化，若没有，则为中文
var language = "zh";
var jsonFile = "stencilset_zh.json";
if (localStorage.getItem("language") === "en-US") {
  jsonFile = "stencilset_en.json";
  language = "en";
}
ACTIVITI.language = language;

ACTIVITI.CONFIG = {
  contextRoot: baseURI + "workflow",
  jsonUrl: frontURI + "/wfapp/editor-app/" + jsonFile,
  viewUrl: frontURI + "/wfapp/editor-app/stencilsets/bpmn2.0/", //view里的svg路径
};

// 去掉路径里的后半截工程目录wfapp/modeler.html
function splitUrl(url) {
  var index = url.indexOf("wfapp/modeler.html");
  return index === -1 ? url : url.substr(0, index);
}

/*属性面板文字提示功能*/
function showToolTip() {
  jQuery(function () {
    jQuery(".question-circle-icon").toolTip({ tipEle: "customTip" });
  });
}

window.transResponse = function (res = {}) {
  // 在这里可以适配后端返回数据格式，以适配KOCA为例:

  if (res.body && res.body.total !== undefined) {
    res.resultData = {};
    res.resultData.dataList = res.body.data;
    res.resultData.total = res.body.total;
  } else {
    res.resultData = res.body;
  }

  return res;
};
