import { MockMethod } from "vite-plugin-mock";

import { getRequestToken, requestParams, resultError, resultSuccess } from "../_util";

export function createFakeUserList() {
  return {
    expireTime: 3600,
    loginName: "admin",
    userNo: "admin",
    userName: "Mock系统管理员",
    userCode: "8888",
    others: {
      birthday: "20190101",
      roleInfos: [],
      operExtAttr: "0",
      education: "1",
      nationality: "1",
      citizenship: "3",
      sex: "2",
      loginName: "admin",
      orgInfo: {},
      nativePlace: "22",
      userName: "系统管理员",
      userIcon: null,
    },
    token:
      "eyJhbGciOiJIUzUxMiJ9.eyJqdGkiOiJhZG1pbiIsInN1YiI6Iuezu-e7n-euoeeQhuWRmCIsInVzZXJUeXBlIjoiMCIsInVzZXJTdGF0dXMiOiIwIiwidXNlckNvZGUiOiI4ODg4Iiwib3RoZXJzIjp7ImJpcnRoZGF5IjoiMjAxOTAxMDEiLCJyb2xlSW5mb3MiOltdLCJvcGVyRXh0QXR0ciI6IjAiLCJlZHVjYXRpb24iOiIxIiwibmF0aW9uYWxpdHkiOiIxIiwiY2l0aXplbnNoaXAiOiIzIiwic2V4IjoiMiIsImxvZ2luTmFtZSI6ImFkbWluIiwib3JnSW5mbyI6e30sIm5hdGl2ZVBsYWNlIjoiMjIiLCJ1c2VyTmFtZSI6Iuezu-e7n-euoeeQhuWRmCIsInVzZXJJY29uIjpudWxsfSwicmVtb3RlSXAiOiIxMC4xMTAuMC40MyIsInBlcm1pc3Npb25zIjpbXSwiYXV0aFJvbGVzIjpbXSwiZXhwIjoxNjg4MDA4Njg0fQ.lV8CICq7r653l1f9z-AQx5g-5f1_QWlyf8_i1X7XhXfOSugwcwFL99x9-HElCgyxEKNjPW_hvIs5ZGCKWT4ZfQ",
  };
}

const fakeCodeList: any = {
  "1": ["1000", "3000", "5000"],

  "2": ["2000", "4000", "6000"],
};
export default [
  // mock user login
  {
    url: "/api/auth/login",
    timeout: 200,
    method: "post",
    response: () => {
      return resultSuccess(createFakeUserList());
    },
  },
  {
    url: "/api/auth/randomCode",
    timeout: 200,
    method: "get",
    response: () => {
      return resultSuccess("");
    },
  },
  {
    url: "/api/auth/logout",
    timeout: 200,
    method: "post",
    response: (request: requestParams) => {
      const token = getRequestToken(request);
      if (!token) return resultError("Invalid token");
      return resultSuccess(undefined, { msg: "Token has been destroyed" });
    },
  },
] as MockMethod[];
