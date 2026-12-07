/** @jest-environment node */
import { getRequestErrorMessage } from "../src/settings/request-error-message";

describe("通知下发表单占用提示", () => {
  const detail = "同年度存在审核未结束的填报任务：机构ORG1，表单1030000，任务N1";
  const hint = "同年度存在审核未结束的填报任务，请重新选择填报项或指定报告期";

  test.each([
    "it-situation/api/work-notice/regulator/save",
    "/api/it-situation/api/work-notice/regulator/save?source=notice",
  ])("仅通知保存接口缩短提示：%s", (url) => {
    const error = { detail, msg: "业务失败" };
    expect(getRequestErrorMessage(error, url)).toBe(hint);
    expect(error.detail).toBe(detail);
  });

  test("兼容HTTP失败响应中的冲突明细", () => {
    expect(getRequestErrorMessage({ response: { data: { detail } } },
      "/api/work-notice/regulator/save")).toBe(hint);
  });

  test("保留其他接口及其他错误的原有提示", () => {
    expect(getRequestErrorMessage({ detail }, "/api/work-notice/regulator/detail")).toBe(detail);
    expect(getRequestErrorMessage({ detail })).toBe(detail);
    expect(getRequestErrorMessage({ detail: "填报指标目录未初始化" },
      "/api/work-notice/regulator/save")).toBe("填报指标目录未初始化");
  });
});

describe("getRequestErrorMessage", () => {
  it("优先显示统一协议中的业务错误详情", () => {
    expect(
      getRequestErrorMessage({
        code: "100100",
        msg: "服务器异常",
        detail: "指标已停用，不允许修改",
      }),
    ).toBe("指标已停用，不允许修改");
  });

  it("没有错误详情时回退到错误消息", () => {
    expect(getRequestErrorMessage({ code: "100100", msg: "服务器异常" })).toBe("服务器异常");
  });

  it("支持 Axios 错误响应中的统一协议错误详情", () => {
    expect(
      getRequestErrorMessage({
        response: {
          data: {
            code: "100100",
            msg: "服务器异常",
            detail: "指标已停用，不允许修改",
          },
        },
      }),
    ).toBe("指标已停用，不允许修改");
  });
});
