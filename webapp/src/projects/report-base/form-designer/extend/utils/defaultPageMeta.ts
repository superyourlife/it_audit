export const defaultPageMeta = {
 "componentName": "kui-b-page",
 "id": 1,
 "label": "页面",
 "props": {
  "compName": "页面",
  "style": {}
 },
 "events": {},
 "alias": "CURD",
 "componentsTree": [],
 "css": "",
 "lifeCycles": {},
 "state": {
  "form": {
   "id": "b97fc49b-ae96-4bce-af5c-a783a5a0916b",
   "value": {},
   "type": "object",
   "defaultValue": {}
  }
 },
 "methods": {
  "submit": {
   "id": "methodmbyoq4uz",
   "name": "submit",
   "value": " function submit (data) {\nemit(\"submit\", data);\n}",
   "props": [
    {
     "paramName": "data",
     "paramType": "string"
    }
   ],
   "logicList": [
    {
     "id": "logic_submit_1750053688594",
     "logicName": "manual",
     "props": {
      "code": "emit(\"submit\", data);"
     }
    }
   ],
   "type": "JSFunction",
   "localVars": [],
   "useScene": "function",
   "label": ""
  },
  "reset": {
   "id": "methodmbyoq4v0",
   "name": "reset",
   "value": " function reset (data) {\nemit(\"reset\", data);\n}",
   "props": [
    {
     "paramName": "data",
     "paramType": "string"
    }
   ],
   "logicList": [
    {
     "id": "logic_reset_1750053688594",
     "logicName": "manual",
     "props": {
      "code": "emit(\"reset\", data);"
     }
    }
   ],
   "type": "JSFunction",
   "localVars": [],
   "useScene": "function",
   "label": ""
  }
 },
 "computed": {},
 "emit": {},
 "env": "vue3",
 "permissions": {},
 "__builtInPageSchema": true,
 "watch": [],
 "condition": {
  "v-show": "",
  "v-if": ""
 },
 "sass": "",
 "params": [],
 "children": [
  {
   "componentName": "KuiWfFormWrapper",
   "id": "node_11",
   "label": "自定义表单",
   "props": {
    "model": {
     "type": "jsExpression",
     "value": "$page.state.form",
     "$isBind$": true,
     "mock": ""
    },
    "labelWidth": 120,
    "padding": "0 0 0 0",
    "linkageRules": [],
    "compName": "自定义表单",
    "size": "small",
    "style": {}
   },
   "events": {
    "submit": {
     "type": "JSExpression",
     "value": "$page.method.submit",
     "mock": ""
    },
    "reset": {
     "type": "JSExpression",
     "value": "$page.method.reset",
     "mock": ""
    }
   },
   "ref": "formWrapperRef",
   "children": []
  }
 ]
};
