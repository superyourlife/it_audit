import Subject from "./Subject";
import { cloneDeep } from "lodash-es";
import { FieldCategory, QueryType } from "@/projects/report-subject/constants";
import { StringExt } from "@antv/x6";
import { transToBackendShape, transToFrontendShape } from "@/projects/report-subject/components/condition-query";

export default class Query {
  parentId: string;
  subject: Subject;
  data: Record<string, any> = {};
  hasPreview = false;
  previewData: Nullable<Record<string, any>> = null;
  hasSave = false;

  get isRoot() {
    return !this.parentId;
  }

  get type() {
    return this.data.nodeType;
  }

  get name() {
    return this.data.nodeName;
  }

  get dataSourceId() {
    switch (this.type) {
      case QueryType.BEX:
        return;

      case QueryType.SQL:
        return this.data.sqlDetail.dataSourceId;

      case QueryType.PROCEDURE:
        return this.data.procedureDetail.dataSourceId;

      case QueryType.TABLE:
        return this.data.tableDetail.dataSourceId;
    }
  }

  static shapeData(rawData) {
    const finalData = rawData;

    // 前端生成id
    if (!finalData.id) {
      // 此处后端做了长度限制, 所以把-去掉
      finalData.id = StringExt.uuid().replaceAll("-", "");
    }

    if (!finalData.joinType) {
      finalData.joinType = "";
    }

    if (!finalData.joinFields) {
      finalData.joinFields = [];
    }

    switch (finalData.nodeType) {
      case QueryType.SQL:
        if (!finalData.sqlDetail) {
          finalData.sqlDetail = {
            dataSourceId: "",
            sql: "select * from create_070801",
          };
        }
        break;
      case QueryType.TABLE:
        if (!finalData.tableDetail) {
          finalData.tableDetail = {
            dataSourceId: "",
            tableId: "",
            conditions: "",
            fields: "",
            columns: [],
          };
        }

        if (finalData.tableDetail.conditions) {
          finalData.tableDetail.conditions = [transToFrontendShape(JSON.parse(finalData.tableDetail.conditions))];
        }

        break;
      case QueryType.BEX:
        if (!finalData.bexDetail) {
          finalData.bexDetail = {
            serviceCode: "",
            api: "listDataSourceConnection",
            params: `{
              "empty": true,
              "innerMap": {
                "additionalProp1": {},
                "additionalProp2": {},
                "additionalProp3": {}
              },
              "additionalProp1": {},
              "additionalProp2": {},
              "additionalProp3": {}
            }`,
            resultPath: "$.body",
          };
        }
        break;
      case QueryType.PROCEDURE:
        if (!finalData.procedureDetail) {
          finalData.procedureDetail = {
            dataSourceId: "",
            // procedureName: "test.proc_1",
            // params: [
            //   {
            //     paramName: "num1",
            //     paramType: "IN",
            //     jdbcType: "INTEGER",
            //     paramValueType: "LITERAL",
            //     paramValue: "1",
            //   },
            //   {
            //     paramName: "num2",
            //     paramType: "IN",
            //     jdbcType: "INTEGER",
            //     paramValueType: "PARAM",
            //     refParamName: "num2",
            //   },
            //   {
            //     paramName: "sum_1",
            //     paramType: "OUT",
            //     jdbcType: "INTEGER",
            //     paramValueType: "PARAM",
            //   },
            // ],
            procedureName: "",
            params: [],
            resultType: "OUT",
          };
        }
        break;
    }

    return finalData;
  }

  shapePreviewData(rawData) {
    const defaultFieldFactory = () => ({
      sourceNodeId: "",
      fieldCategory: "",
      fieldName: "",
      fieldType: "",
      fieldFormat: "",
      sourceFieldName: "",
      sourceFieldType: "",
      isShow: "1",
      remark: "",
      expression: "",
    });
    rawData.fields = rawData.fields.map((item) => ({
      ...defaultFieldFactory(),
      ...item,
      sourceNodeId: this.data.id,
      fieldCategory: FieldCategory.DIMENSION,
      fieldName: item.sourceFieldName,
      fieldType: item.physicsFieldType,
      sourceFieldType: item.sourceFieldType,
    }));

    return rawData;
  }

  constructor(data, parentId, subject) {
    this.parentId = parentId;
    this.data = data;
    this.subject = subject;
  }

  setPreviewData(data) {
    this.previewData = data;
    this.hasPreview = true;
  }

  clearPreviewData() {
    this.previewData = null;
    this.hasPreview = false;
  }

  syncFieldsToSubject(fields?) {
    this.subject.syncQueryFields(this.data.id, fields || this.previewData?.fields || [], !fields);
  }

  handleSave(fields?) {
    this.syncFieldsToSubject(fields);
    this.hasSave = true;
    this.subject.updateGraph("join-type", this.data.id);
    this.subject.updateGraph("update-name", this.data.id);
    this.subject.setActiveQuery();
  }

  trans2PreviewForm() {}

  trans2SaveForm() {
    let finalForm = cloneDeep(this.data);

    if (!this.subject.isBackendQuery(finalForm.id)) {
      finalForm.frontId = finalForm.id;
      delete finalForm.id;
    } else {
      delete finalForm.frontId;
    }

    // data.fields是后端返回的
    finalForm.fields = this.previewData?.fields || this.data.fields;
    finalForm.parentId = this.parentId;

    switch (this.type) {
      case QueryType.BEX:
        return finalForm;
      case QueryType.SQL:
        return finalForm;
      case QueryType.PROCEDURE:
        return finalForm;
      case QueryType.TABLE:
        finalForm.tableDetail.conditions = JSON.stringify(
          transToBackendShape(finalForm.tableDetail.conditions?.[0], this.subject.allParams)
        );

        return finalForm;
      default:
        return finalForm;
    }
  }

  buildBackup() {
    return cloneDeep({
      data: this.data,
      hasPreview: this.hasPreview,
      previewData: this.previewData,
    });
  }

  revertToBackup() {
    const backup = this.subject.activeQueryBackup;
    this.data = backup.data;
    this.hasPreview = backup.hasPreview;
    this.previewData = this.previewData;
  }
}
