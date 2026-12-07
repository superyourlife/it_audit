import { MockMethod } from "vite-plugin-mock";

import { resultSuccess } from "../_util";

const fakerRes = "xxxxxx";

export default [
  {
    url: "/api/admin/front/user/parameter",
    timeout: 1000,
    method: "post",
    response: () => {
      return resultSuccess(fakerRes);
    },
  },
] as MockMethod[];
