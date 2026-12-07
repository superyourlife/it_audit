import { getCurrentInstance } from "vue";
export const useBusinessApi = () => {
  const $http = getCurrentInstance()?.proxy.$http;


  const getComGroupTree = () => {
    // return $http!.get("group");
    return new Promise((resolve) => {
      resolve({
        data: {
          groupList: [
            {
              id: 100034,
              groupCode: "zjfz2",
              groupName: "组件分组2",
              createdBy: "admin",
              updatedBy: "admin",
              createdAt: "2024-06-28 11:27:16",
              updatedAt: "2024-06-28 11:27:16",
              compList: [
                {
                  id: 100048,
                  groupId: 100034,
                  compCode: "zjdm2_copy",
                  compName: "组件名称2_副本",
                  compRemark: "",
                },
                {
                  id: 100047,
                  groupId: 100034,
                  compCode: "zjdm2",
                  compName: "组件名称2",
                  compRemark: "",
                },
              ],
            },
            {
              id: 100033,
              groupCode: "zjfz",
              groupName: "组件分组",
              createdBy: "admin",
              updatedBy: "admin",
              createdAt: "2024-06-28 11:27:16",
              updatedAt: "2024-06-28 11:27:16",
              compList: [],
            },
            {
              id: 100032,
              groupCode: "a",
              groupName: "a",
              createdBy: "admin",
              updatedBy: "admin",
              createdAt: "2024-06-28 11:11:01",
              updatedAt: "2024-06-28 11:11:01",
              compList: [
                {
                  id: 100043,
                  groupId: 100032,
                  compCode: "a",
                  compName: "a",
                  compRemark: "a",
                },
              ],
            },
            {
              id: 100000,
              groupCode: "fz1",
              groupName: "分组1",
              createdBy: "guest",
              updatedBy: "guest",
              createdAt: "2023-06-14 09:11:06",
              updatedAt: "2023-06-14 09:11:06",
              compList: [
                {
                  id: 100040,
                  groupId: 100000,
                  compCode: "test02",
                  compName: "test02",
                  compRemark: "test02",
                },
                {
                  id: 100037,
                  groupId: 100000,
                  compCode: "111",
                  compName: "111",
                  compRemark: "",
                },
                {
                  id: 100035,
                  groupId: 100000,
                  compCode: "ces1ss",
                  compName: "ces1",
                  compRemark: "",
                },
                {
                  id: 100024,
                  groupId: 100000,
                  compCode: "dd",
                  compName: "得到",
                  compRemark: "",
                },
                {
                  id: 100006,
                  groupId: 100000,
                  compCode: "crud",
                  compName: "crud",
                  compRemark: "",
                },
              ],
            },
          ],
          compList: [],
        },
      });
    });
  };

  return {
    getComGroupTree,
  };
};
