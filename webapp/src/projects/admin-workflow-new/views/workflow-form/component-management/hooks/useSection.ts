
const DEFAULT_SECTION_CODE = {
  "componentName": "KuiWfSectionContainer",
  "id": "",
  "label": "表单区块",
  "props": {
    "label": "表单区块",
    "closable": true,
  },
  "events": {

  },
  "condition": {
    "v-show": "",
    "v-if": ""
  },
  "children": [

  ]
}
export const useSection = () => {

  function generateId() {
    return `node_${Date.now()}`;
  }

  function createDefaultSectionCode() {
    const res = JSON.parse(JSON.stringify(DEFAULT_SECTION_CODE));
    res.id = generateId();
    return res
  }

  return {
    createDefaultSectionCode
  }
}