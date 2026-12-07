import { LocationQuery } from "vue-router";

// TODO: 业务方实现
// 提交表单
export async function submitForm(
  formData: Record<string, any>,
  query: LocationQuery
): Promise<void> {
  console.log(formData, query);
}

// TODO: 业务方实现
// 获取节点信息
export async function getWorkflowInfo(
  query: LocationQuery
): Promise<{ data: { permission: any } }> {
  return {
    data: {
      permission: [],
    },
  };
}
