import type { TechRiskDomainAdd, TechRiskDomainModify } from "./api";

export type DomainEditorAddBody = TechRiskDomainAdd;

export interface DomainEditorForm {
  id?: string;
  domainName: string;
  domainCode: string;
  domainDesc: string;
  defaultTimeStrategyId?: string;
  state: "0" | "1";
  revision?: number;
}

export interface DomainEditorGateway {
  add(body: TechRiskDomainAdd): Promise<unknown>;
  modify(body: TechRiskDomainModify): Promise<unknown>;
}

export async function submitDomainEditor(
  form: DomainEditorForm,
  gateway: DomainEditorGateway,
): Promise<void> {
  const addBody: TechRiskDomainAdd = {
    domainName: form.domainName.trim(),
    domainCode: form.domainCode.trim(),
    domainDesc: form.domainDesc.trim() || undefined,
    state: form.state,
  };

  if (!form.id) {
    await gateway.add(addBody);
    return;
  }

  if (form.revision === undefined) {
    throw new Error("编辑领域缺少乐观锁版本");
  }

  await gateway.modify({
    ...addBody,
    id: form.id,
    defaultTimeStrategyId: form.defaultTimeStrategyId || undefined,
    revision: form.revision,
  });
}
