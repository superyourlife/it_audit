import {
  fromScheduleResponse,
  isScheduleSaveAllowed,
  toScheduleSaveRequest,
} from "../src/projects/audit/views/technology-risk-management/model-management/schedule-contract";
import {
  buildRunRequest,
  isRunSubmitAllowed,
  runConfirmationMessage,
  toEditableRunScope,
} from "../src/projects/audit/views/technology-risk-management/model-management/run-scope-contract";
import {
  consumeRerunNavigation,
  createRerunNavigation,
} from "../src/projects/audit/views/technology-risk-management/model-management/rerun-navigation";
import type {
  TechRiskRunSubmit,
  TechRiskScheduleResponse,
  TechRiskScheduleSave,
  TechRiskScopeResponse,
} from "../src/projects/audit/views/technology-risk-management/model-management/types";

const nestedScope: TechRiskScopeResponse = {
  id: "scope-1",
  domainId: "domain-1",
  type: "CATEGORY",
  categoryIds: ["c-1"],
  sceneIds: [],
};

function scheduleResponse(): TechRiskScheduleResponse {
  return {
    id: "schedule-1",
    modelId: "model-1",
    modelName: "模型一",
    scheduleName: "月度运行",
    timeStrategyId: "strategy-1",
    timeStrategyName: "本月",
    periodType: "MONTHLY",
    firstRunTime: "2026-09-01 00:00:00",
    nextRunTime: "2026-10-01 00:00:00",
    scopeId: "scope-1",
    scope: nestedScope,
    enabledFlag: "1",
    revision: 2,
  };
}

function scheduleValue(): TechRiskScheduleSave {
  return {
    id: "schedule-1",
    name: "月度运行",
    modelId: "model-1",
    timeStrategyId: "strategy-1",
    scope: {
      type: "CATEGORY",
      categoryIds: ["c-1"],
      sceneIds: [],
      objectCount: 3,
    },
    firstRunTime: "2026-09-01 00:00:00",
    period: "MONTHLY",
    enabled: true,
    revision: 2,
  };
}

function runForm(): TechRiskRunSubmit {
  return {
    modelId: "model-1",
    versionId: "version-1",
    timeStrategyId: "strategy-1",
    scope: {
      type: "CATEGORY",
      categoryIds: ["c-2", "c-1", "c-2"],
      sceneIds: [],
      objectCount: 4,
    },
    remark: "重新运行",
  };
}

test("maps the nested schedule scope without parsing a legacy CSV field", () => {
  const result = fromScheduleResponse(scheduleResponse());

  expect(result.scopeId).toBe("scope-1");
  expect(result.scope).toEqual({
    type: "CATEGORY",
    categoryIds: ["c-1"],
    sceneIds: [],
    objectCount: 0,
  });
});

test("schedule save sends only the nested scope contract", () => {
  const value = scheduleValue();

  const request = toScheduleSaveRequest(value);

  expect(request.scope).toEqual(value.scope);
  expect(request).not.toHaveProperty("scopeIds");
  expect(request).not.toHaveProperty("scopeType");
  expect(request).not.toHaveProperty("categoryIds");
  expect(request).not.toHaveProperty("sceneIds");
});

test("rerun keeps scope identity when normalized ID sets are equal", () => {
  const form = runForm();
  const originalScope: TechRiskScopeResponse = {
    ...nestedScope,
    categoryIds: ["c-1", "c-2"],
  };

  expect(buildRunRequest(form, originalScope)).toEqual({
    ...form,
    scopeId: "scope-1",
  });
});

test("rerun omits scope identity after the rule changes", () => {
  const form = runForm();
  const originalScope: TechRiskScopeResponse = {
    ...nestedScope,
    categoryIds: ["c-1", "c-2"],
  };
  form.scope.categoryIds = ["c-3"];

  expect(buildRunRequest(form, originalScope)).toEqual(form);
  expect(buildRunRequest(form, originalScope)).not.toHaveProperty("scopeId");
});

test("editable rerun scope preserves inactive rule IDs while deriving current object count", () => {
  const originalScope: TechRiskScopeResponse = {
    ...nestedScope,
    categoryIds: ["c-active", "c-inactive"],
  };

  const editable = toEditableRunScope(
    originalScope,
    [{ id: "c-active", objectIds: ["o-1", "o-2"] }],
    [],
    5,
  );

  expect(editable).toEqual({
    type: "CATEGORY",
    categoryIds: ["c-active", "c-inactive"],
    sceneIds: [],
    objectCount: 2,
  });
  expect(editable.categoryIds).not.toBe(originalScope.categoryIds);
});

test("rerun navigation never applies an old payload to another model", () => {
  const pending = createRerunNavigation({
    modelId: "model-1",
    timeStrategyId: "strategy-1",
    scopeId: "scope-1",
    scope: nestedScope,
  });

  const result = consumeRerunNavigation(pending, "manual", "model-2");

  expect(result.payload).toBeUndefined();
  expect(result.pending).toBeUndefined();
});

test("ordinary manual navigation clears an already active rerun payload", () => {
  const result = consumeRerunNavigation(undefined, "manual", "model-1");

  expect(result).toEqual({ pending: undefined, payload: undefined });
});

test("matching rerun navigation is consumed once and deep-cloned", () => {
  const pending = createRerunNavigation({
    modelId: "model-1",
    scopeId: "scope-1",
    scope: nestedScope,
  });

  const first = consumeRerunNavigation(pending, "manual", "model-1");
  const second = consumeRerunNavigation(first.pending, "manual", "model-1");

  expect(first.payload).toEqual(pending?.payload);
  expect(first.payload).not.toBe(pending?.payload);
  expect(first.payload?.scope.categoryIds).not.toBe(pending?.payload.scope.categoryIds);
  expect(second.payload).toBeUndefined();
});

test("existing schedule preserves inactive scene IDs and may save unchanged fields", () => {
  const originalScope: TechRiskScopeResponse = {
    ...nestedScope,
    type: "SCENE",
    categoryIds: [],
    sceneIds: ["scene-inactive"],
  };
  const editable = toEditableRunScope(originalScope, [], [], 0);

  expect(editable).toEqual({
    type: "SCENE",
    categoryIds: [],
    sceneIds: ["scene-inactive"],
    objectCount: 0,
  });
  expect(isScheduleSaveAllowed(editable, originalScope)).toBe(true);
});

test("new or explicitly changed schedule scope still requires current objects", () => {
  const emptySceneScope = {
    type: "SCENE" as const,
    categoryIds: [],
    sceneIds: [],
    objectCount: 0,
  };

  expect(isScheduleSaveAllowed(emptySceneScope)).toBe(false);
  expect(isScheduleSaveAllowed(emptySceneScope, nestedScope)).toBe(false);
});

test("unchanged rerun may submit an empty current resolution for backend validation", () => {
  const form = runForm();
  form.scope = {
    type: "CATEGORY",
    categoryIds: ["c-1"],
    sceneIds: [],
    objectCount: 0,
  };

  expect(isRunSubmitAllowed(form, nestedScope, "")).toBe(true);
  expect(runConfirmationMessage(false, form, nestedScope)).toBe(
    "确认按原范围重新解析当前有效对象并立即执行吗？",
  );
});

test("run confirmation uses an explicit question for the selected object count", () => {
  const form = runForm();

  expect(runConfirmationMessage(false, form)).toBe("确认立即执行 4 个对象吗？");
  expect(runConfirmationMessage(true, form)).toBe("确认试跑最多 4 个对象吗？");
});

test("ordinary or changed run scope with no current objects remains disabled", () => {
  const form = runForm();
  form.scope = {
    type: "CATEGORY",
    categoryIds: ["c-inactive"],
    sceneIds: [],
    objectCount: 0,
  };

  expect(isRunSubmitAllowed(form, undefined, "")).toBe(false);
  expect(isRunSubmitAllowed(form, nestedScope, "")).toBe(false);
});
