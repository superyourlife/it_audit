export type Rule = {
  name: string;
  status: "running" | "paused";
  criteria: Criteria;
  actions: any[];
};

export type Criteria = {
  logic?: string;
  conditions?: Criteria[];
  field?: string;
  operator?: string;
  value?: string;
  valueType?: string;
};
