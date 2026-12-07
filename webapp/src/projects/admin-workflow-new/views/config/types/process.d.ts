/**
 * solutionId 流程方案id
 *
 * processDefinitionId 流程定义id，流程方案id 一对多 流程定义id
 */
export type ProcessType = {
  solutionId: string;
  processDefinitionId: string;
  solutionKey: string;
  solutionName: string;
  description: string;
  category: string;
  createTime: string;
  updateTime: string;
  deployedId: string;
  deployedKey: string;
  deployedName: string;
  deployedVersion: string;
  status: number;
  tenantId: string;
  paintTool: string;
  processSolutionUserLinkValue: any[];
  canStartGroupsJson: string;
};
