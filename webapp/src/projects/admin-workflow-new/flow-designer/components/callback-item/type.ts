export type ParamField = {
  paramName: string;
  paramValue: string | number | boolean;
  paramType: keyof String | Number | Boolean;
};

export type CallbackValue = {
  type?: string;
  bean?: string;
  addressType?: string;
  url?: string;
  path?: string;
  serviceName?: string;
  retryCount?: number;
  param: Record<string, string | number | boolean>;
  // param: ParamField[];
};

export type CallbackType = {
  label: string;
  value: any;
  change?: (...args) => void;
};
