import { MockMethod } from "vite-plugin-mock";

import { resultSuccess } from "../_util";

const fakerRes = {
  envCode: "master",
  envMark: "开发环境",
  primaryColor: "#0084f4",
  logo: "",
  watermark: "0",
  isTracking: "0",
  timeout: 5000,
  envVersion: "",
  appTitle: "金证云原生平台",
};

export default [
  {
    url: "/api/admin/front/profiles",
    timeout: 1000,
    method: "get",
    response: () => {
      return resultSuccess(fakerRes);
    },
  },
] as MockMethod[];
