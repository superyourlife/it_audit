export const QueryType = {
  SQL: "SQL",
  PROCEDURE: "PROCEDURE",
  TABLE: "TABLE",
  BEX: "BEX",
};

export const QueryInfosMap = {
  [QueryType.SQL]: {
    label: "reportSubject.constants.queryTypes.sqlScript",
    icon: "sql",
    value: QueryType.SQL,
  },
  [QueryType.BEX]: {
    label: "reportSubject.constants.queryTypes.bexQuery",
    icon: "bex",
    value: QueryType.BEX,
  },
  [QueryType.PROCEDURE]: {
    label: "reportSubject.constants.queryTypes.procedure",
    icon: "procedure",
    value: QueryType.PROCEDURE,
  },
  [QueryType.TABLE]: {
    label: "reportSubject.constants.queryTypes.table",
    icon: "table",
    value: QueryType.TABLE,
  },
};

export enum QueryJoinTypes {
  LEFT = "LEFT JOIN",
  RIGHT = "RIGHT JOIN",
  INNER = "INNER JOIN",
  FULL = "FULL JOIN",
}

export const QueryJoinTypeInfos = {
  [QueryJoinTypes.FULL]: {
    icon: "full-join",
  },
  [QueryJoinTypes.LEFT]: {
    icon: "left-join",
  },
  [QueryJoinTypes.RIGHT]: {
    icon: "right-join",
  },
  [QueryJoinTypes.INNER]: {
    icon: "inner-join",
  },
};

export enum FieldCategory {
  METRIC = "METRIC",
  DIMENSION = "DIMENSION",
}

export const FieldCategoryInfosMap = {
  [FieldCategory.METRIC]: {
    label: "reportSubject.constants.fieldCategories.metric",
    value: FieldCategory.METRIC,
  },
  [FieldCategory.DIMENSION]: {
    label: "reportSubject.constants.fieldCategories.dimension",
    value: FieldCategory.DIMENSION,
  },
};

export enum FieldDataType {
  TEXT = "TEXT",
  INTEGER = "INTEGER",
  NUMBER = "NUMBER",
  DATE = "DATE",
  OBJECT = "OBJECT",
  ARRAY = "ARRAY",
}

export enum ParamsType {
  TEXT = "TEXT",
  INTEGER = "INTEGER",
  NUMBER = "NUMBER",
  DATE = "DATE",
  OBJECT = "OBJECT",
  ARRAY = "ARRAY",
}

export const ParamsTypeInfoMap = {
  [ParamsType.TEXT]: {
    defaultValue: "",
    icon: "text",
  },
  [ParamsType.INTEGER]: {
    defaultValue: 0,
    icon: "integer",
  },
  [ParamsType.NUMBER]: {
    defaultValue: 0,
    icon: "number",
  },
  [ParamsType.DATE]: {
    defaultValue: "",
    icon: "date",
  },
  [ParamsType.OBJECT]: {
    defaultValue: "{}",
    icon: "object",
  },
  [ParamsType.ARRAY]: {
    defaultValue: "[]",
    icon: "array",
  },
};
