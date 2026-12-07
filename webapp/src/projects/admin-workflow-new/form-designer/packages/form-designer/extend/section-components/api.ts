import { getCurrentInstance } from 'vue';
import ApiList from "../../../../url.config";

export async function querySectionGroupTree() {
  const { $http } = getCurrentInstance()?.proxy!
  const { data } = await $http!.post(ApiList.sectionList, {activeStatus:1, includeMeta: true});
  return {groupList: data};
  // return {
  //   groupList: [
  //     {
  //       groupName: "默认",
  //       id: 123,
  //       secList: [
  //         {
  //           sectionName: "项目详情",
  //           sectionCode: "projectDetail",
  //           description: "test",
  //           groupId: 123,
  //           id: 234,
  //         },
  //       ],
  //     },
  //   ],
  // };
}

export async function querySectionMeta(id) {
  const { $http } = getCurrentInstance()?.proxy!
  const { data } = await $http!.get(ApiList.sectionMeta, {id});
  return JSON.parse(data.sectionMeta);
  // return JSON.parse(
  //   '{"componentName":"LcDiv","id":"node_1000072","label":"区块容器","props":{"is":"div","isBlock":false,"compName":"区块容器","__Init":{"type":"JSExpression","value":"()=>{\\n  state.form.name = \\"熊富全\\";\\n  state.form.code=\\"xiongfuquan\\";\\n}"},"style":{}},"events":{},"componentMetaFrom":"KuiWfSectionContainer","condition":{"v-show":"","v-if":""},"children":[{"componentName":"KuiWfInput","id":"node_1000073","label":"单行文本","props":{"label":"单行文本","prop":"name","tips":"","width":"50%","placeholder":"请输入","clearable":true,"compName":"单行文本","style":{}},"events":{},"ref":""},{"componentName":"KuiWfInput","id":"node_1000074","label":"单行文本","props":{"label":"单行文本","prop":"code","tips":"","width":"50%","placeholder":"请输入","clearable":true,"compName":"单行文本","style":{}},"events":{},"ref":"","condition":{}}]}',
  // );
}
