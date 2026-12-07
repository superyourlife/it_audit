import { useUserStore } from "@szkingdom.koca/template/store/modules/user";

const ROLE_TECH_DEPT = "\u79d1\u6280\u53f8";
const ROLE_CSRC_REGION = "\u8bc1\u76d1\u5c40";
const ROLE_CSTC = "\u4e2d\u8bc1\u6280\u672f";
const ROLE_CORE_INSTITUTION = "\u6838\u5fc3\u673a\u6784\u4eba\u5458";
const ROLE_INSTITUTION = "\u673a\u6784\u4eba\u5458";

function currentUserPayload() {
  const userStore = useUserStore();
  const detail = (userStore.detail || {}) as Record<string, any>;
  const userInfo = ((userStore as any).getUserInfo || (userStore as any).userInfo || {}) as Record<
    string,
    any
  >;
  return { detail, userInfo };
}

export function currentOrgCode() {
  const { detail, userInfo } = currentUserPayload();
  return detail.orgCode
    || detail.orgNo
    || detail.orgId
    || detail.orgInfo?.orgCode
    || detail.orgInfo?.orgNo
    || detail.orgInfo?.orgId
    || detail.others?.orgInfo?.orgCode
    || detail.others?.orgInfo?.orgNo
    || detail.others?.orgInfo?.orgId
    || userInfo.orgCode
    || userInfo.orgNo
    || userInfo.orgId
    || userInfo.orgInfo?.orgCode
    || userInfo.orgInfo?.orgNo
    || userInfo.orgInfo?.orgId
    || userInfo.others?.orgInfo?.orgCode
    || userInfo.others?.orgInfo?.orgNo
    || userInfo.others?.orgInfo?.orgId
    || "";
}

export function currentOrgName() {
  const { detail, userInfo } = currentUserPayload();
  return detail.orgName
    || detail.orgInfo?.orgName
    || detail.others?.orgInfo?.orgName
    || userInfo.orgName
    || userInfo.orgInfo?.orgName
    || userInfo.others?.orgInfo?.orgName
    || "";
}

export function currentRoleType() {
  return currentRoleNames()[0] || "";
}

export function currentRoleNames() {
  const { detail, userInfo } = currentUserPayload();
  const names = [
    ...roleNamesFrom(detail.roleInfos),
    ...roleNamesFrom(detail.others?.roleInfos),
    ...roleNamesFrom(userInfo.roleInfos),
    ...roleNamesFrom(userInfo.others?.roleInfos),
    detail.roleName,
    detail.others?.roleName,
    userInfo.roleName,
    userInfo.others?.roleName,
    detail.currentRole?.roleName,
    detail.others?.currentRole?.roleName,
    userInfo.currentRole?.roleName,
    userInfo.others?.currentRole?.roleName,
    ...roleNamesFrom(detail.roles),
    ...roleNamesFrom(detail.others?.roles),
    ...roleNamesFrom(detail.roleList),
    ...roleNamesFrom(detail.others?.roleList),
    ...roleNamesFrom(userInfo.roles),
    ...roleNamesFrom(userInfo.others?.roles),
    ...roleNamesFrom(userInfo.roleList),
    ...roleNamesFrom(userInfo.others?.roleList),
  ]
    .map((item) => normalizeRegulatorRoleName(String(item || "")))
    .filter(Boolean);
  return Array.from(new Set(names));
}

export function isTechDeptUser() {
  return hasRoleName(ROLE_TECH_DEPT);
}

export function isCsrcRegionUser() {
  return hasRoleName(ROLE_CSRC_REGION);
}

export function isCstcUser() {
  return hasRoleName(ROLE_CSTC);
}

export function isInstitutionUser() {
  return hasRoleName(ROLE_INSTITUTION);
}

export function isCoreInstitutionUser() {
  return hasRoleName(ROLE_CORE_INSTITUTION);
}

function roleNamesFrom(value: any) {
  if (!Array.isArray(value)) {
    return [];
  }
  return value.map((role) => role?.roleName).filter(Boolean);
}

function hasRoleName(roleName: string) {
  return currentRoleNames().some((item) => item.includes(roleName));
}

function normalizeRegulatorRoleName(value: string) {
  const roleName = String(value || "").trim();
  if (roleName.includes(ROLE_TECH_DEPT)) {
    return ROLE_TECH_DEPT;
  }
  if (roleName.includes(ROLE_CSRC_REGION)) {
    return ROLE_CSRC_REGION;
  }
  if (roleName.includes(ROLE_CSTC)) {
    return ROLE_CSTC;
  }
  if (roleName.includes(ROLE_CORE_INSTITUTION)) {
    return ROLE_CORE_INSTITUTION;
  }
  if (roleName.includes(ROLE_INSTITUTION)) {
    return ROLE_INSTITUTION;
  }
  return roleName;
}
