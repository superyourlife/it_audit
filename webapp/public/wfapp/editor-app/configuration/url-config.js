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
var KISBPM = KISBPM || {};

KISBPM.URL = {
  // 获取流程图模板设计数据
  getModel: function(modelId) {
    return ACTIVITI.CONFIG.contextRoot + '/model/' + modelId + '/json';
  },
  // 获取流程方案配置设计数据
  getSolution: function(solutionId) {
    return ACTIVITI.CONFIG.contextRoot + '/processDef/solutionDetail?solutionId=' + solutionId;
  },
  //
  getStencilSet: function() {
    return ACTIVITI.CONFIG.contextRoot + '/editor/stencilset?version=' + Date.now();
  },
  // 保存流程图设计数据
  putModel: function(modelId) {
    return ACTIVITI.CONFIG.contextRoot + '/model/' + modelId + '/save';
  },
  // 保存流程方案配置设计数据
  putSolution: function(solutionId) {
    return ACTIVITI.CONFIG.contextRoot + '/processDef/' + solutionId + '/save';
  },
  /*
     获取流程启动回调接口   getCallbackOptions(4),
     获取流程运行时回调接口   getCallbackOptions(6),
     获取流程结束回调接口   getCallbackOptions(5),
     获取任务监听器  getCallbackOptions(1),
     获取超时延期规则   getCallbackOptions(2)
   */
  getCallbackOptions: function(type) {
    return ACTIVITI.CONFIG.contextRoot + '/bean/query?type=' + type;
  },
};
