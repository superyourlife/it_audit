import {
  arrayToTree,
  dfsCollect,
  dfsMap,
  traverse,
} from "/@/projects/report-subject/utils";
import Query from "./Query";
import { cloneDeep, omit, pick, difference, intersection } from "lodash-es";
import { Events } from "@antv/x6";
import {
  querySystemParamList,
  queryDicts,
  queryCalciteFuntions,
} from "@/projects/report-subject/service";

export default class Subject extends Events {
  id: string = "";
  subjectName: string = "";
  activeQuery: Nullable<Query> = null;
  activeQueryBackup: any;
  // id无论是前端生成还是后端生成，都作为唯一标识
  querysMap: Map<string, Query> = new Map();
  // 此处用来区分前端还是后端生成的
  backendQueryIds: string[] = [];
  renderNodeList: any[] = [];
  fields: Record<string, any>[] = [];
  customParams: Record<string, any>[] = [];
  systemParamsLoaded: Boolean = false;
  systemParams: Record<string, any>[] = [];
  dictsLoaded: Boolean = false;
  dicts: Record<string, any> = {};
  calciteFuntionsLoaded: Boolean = false;
  calciteFuntions: Record<string, any>[] = [];
  enableRuntimePage: boolean = false;
  enableNodePage: boolean = false;

  get allParams() {
    return [...this.systemParams, ...this.customParams];
  }

  get isCrossDs() {
    const dsIds = [...this.querysMap.values()]
      .map((item) => item.dataSourceId)
      .filter(Boolean);
    return new Set(dsIds).size > 1;
  }

  get isEmpty() {
    return this.querysMap.size === 0;
  }

  constructor() {
    super();
  }

  normalizeData(rawData) {
    if (!rawData) {
      return {
        id: null,
        subjectName: "新建数据主题",
        nodeList: [],
        customParams: [],
        subjectFields: [],
      };
    } else {
      return rawData;
    }
  }

  init(data?, fromBackend = true) {
    this.reset();

    data = this.normalizeData(data);

    [
      "id",
      "subjectName",
      "customParams",
      "subjectFields",
      "enableRuntimePage",
      "enableNodePage",
    ].forEach((key) => {
      if (key === "subjectFields") {
        this.fields = data.subjectFields;
      } else {
        this[key] = data[key];
      }
    });

    traverse(data.nodeList, (node, parent) => {
      const cloneNode = omit(cloneDeep(node), "children");
      this.createQuery(cloneNode, parent?.id);
      fromBackend && this.backendQueryIds.push(node.id);
    });

    this.setRenderNodeList(data.nodeList);

    this.initDicts();
    this.initSystemParams();
    this.initCalciteFunctions();
  }

  reset() {
    this.querysMap.clear();
    this.backendQueryIds.length = 0;
  }

  isBackendQuery(id) {
    return this.backendQueryIds.includes(id);
  }

  async initSystemParams() {
    if (this.systemParamsLoaded) {
      return;
    }

    const data = await querySystemParamList();

    this.systemParams = data.map((item) => ({
      ...item,
      isSystemParam: true,
    }));

    this.systemParamsLoaded = true;
  }

  async initDicts() {
    if (this.dictsLoaded) {
      return;
    }

    this.dicts = await queryDicts();
    this.dictsLoaded = true;
  }

  async initCalciteFunctions() {
    if (this.calciteFuntionsLoaded) {
      return;
    }

    this.calciteFuntions = await queryCalciteFuntions();
    this.calciteFuntionsLoaded = true;
  }

  getDictByKey(key) {
    return this.dicts[key];
  }

  addCustomParam(param) {
    this.customParams.push(param);
  }

  addCustomParamsList(paramsList) {
    this.customParams.push(...paramsList);
  }

  updateCustomParam(oriParamName, param) {
    const existItem = this.customParams.find(
      (item) => item.paramName === oriParamName
    );

    Object.assign(existItem!, param);
  }

  deleteCustomParam(paramName) {
    const index = this.customParams.findIndex(
      (item) => item.paramName === paramName
    );
    if (index !== -1) {
      this.customParams.splice(index, 1);
    }
  }

  addComputedField(field) {
    this.fields.push(field);
  }

  updateComputedField(oriFieldName, field) {
    const updateIndex = this.fields.findIndex(
      (i) => i.fieldName === oriFieldName
    );

    if (updateIndex !== -1) {
      Object.assign(this.fields[updateIndex], field);
    }
  }

  deleteComputedField(fieldName) {
    const delIndex = this.fields.findIndex((i) => i.fieldName === fieldName);

    if (delIndex !== -1) {
      this.fields.splice(delIndex, 1);
    }
  }

  getQueryById(id) {
    return this.querysMap.get(id);
  }

  getQueryTypeById(id) {
    return this.getQueryById(id)?.type;
  }

  createQuery(data, parentId?) {
    const shapedData = Query.shapeData(data);
    const newQuery = new Query(shapedData, parentId, this);

    this.querysMap.set(shapedData.id, newQuery);
    return newQuery;
  }

  updateQuery() {}

  deleteQuery(id) {
    const allQuerys = [...this.querysMap.values()];
    const fullTree = arrayToTree(allQuerys, (item) => item.data.id);

    const targetNode = dfsCollect(
      fullTree[0],
      (item) => item.data.id === id
    )?.[0];

    if (!targetNode) return;
    const deleteNodeIds = dfsCollect(
      targetNode,
      (item) => item.data.id,
      (item) => item.data.id
    );

    deleteNodeIds.forEach((id) => {
      this.querysMap.delete(id);
    });

    this.fields = this.fields.filter(
      (item) => !deleteNodeIds.includes(item.sourceNodeId)
    );
  }

  setRenderNodeList(nodeList) {
    this.renderNodeList = nodeList;
  }

  renderGraph() {
    if (!this.renderNodeList.length) return;

    const graphData = dfsMap(this.renderNodeList[0], (node) => {
      const pickData = pick(node, [
        "id",
        "nodeName",
        "nodeType",
        "joinType",
        "children",
      ]);
      return {
        ...pickData,
      };
    });

    this.emit("graph-render", graphData);
  }

  updateGraph(updateType: "join-type" | "delete-node" | "update-name", id) {
    const queryData = this.getQueryById(id)?.data;
    this.emit("graph-update", {
      updateType,
      nodeId: id,
      ...queryData,
    });
  }

  trans2SaveOrPreviewForm() {
    const allQuerys = [...this.querysMap.values()];
    const nodeListTree = arrayToTree(
      allQuerys.map((item) => item.trans2SaveForm()),
      (item) => item.frontId || item.id
    );

    return {
      id: this.id,
      subjectName: this.subjectName,
      nodeList: nodeListTree,
      customParams: this.customParams,
      subjectFields: this.fields,
    };
  }

  setActiveQuery(id?) {
    if (!id) {
      this.activeQuery = null;
    } else {
      this.activeQuery = this.getQueryById(id)!;
      this.activeQueryBackup = this.activeQuery.buildBackup();
    }
  }

  /**
   * 同步字段
   * @param queryId
   * @param newFields
   * @param fromPreview 是从preview的fields同步过来
   */
  syncQueryFields(queryId, newFields, fromPreview) {
    const result: any[] = [];

    const newFieldsMap = new Map();
    newFields.forEach((item) => {
      newFieldsMap.set(item.sourceFieldName, item);
    });
    const oldFields = this.fields.filter(
      (item) => item.sourceNodeId === queryId
    );
    const oldFieldNames = oldFields.map((item) => item.sourceFieldName);
    const newFieldNames = newFields.map((item) => item.sourceFieldName);
    const addNames = difference(newFieldNames, oldFieldNames);
    const updateNames = intersection(oldFieldNames, newFieldNames);

    this.fields.forEach((item) => {
      if (item.sourceNodeId !== queryId) {
        result.push(item);
      } else {
        const newField = newFieldsMap.get(item.sourceFieldName);
        // 预览来的fields，只更新部份字段
        const updateField = fromPreview
          ? pick(newField, ["sourceFieldName", "sourceFieldType"])
          : newField;

        if (updateNames.includes(item.sourceFieldName)) {
          result.push({
            ...item,
            ...updateField,
          });
        }
      }
    });

    result.push(
      ...newFields.filter((item) => addNames.includes(item.sourceFieldName))
    );

    this.fields = result;
  }
}
