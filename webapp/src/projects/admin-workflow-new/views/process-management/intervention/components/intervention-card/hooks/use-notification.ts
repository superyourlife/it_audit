import { getCurrentInstance } from "vue";
import apiList from "/@/projects/admin-workflow-new/url.config";
export const useNotification = (props) => {
  const { $http } = getCurrentInstance()?.proxy!;

  const notificationTemplateType = ref("SYSTEM");
  const notificationTemplateTypeOpts = [
    {
      label: "系统默认",
      value: "SYSTEM",
    },
    {
      label: "自定义",
      value: "CUSTOM",
    },
  ];

  const notificationTypeOpts = ref([]);
  const notificationTemplateOpts = ref([]);

  async function getAllNotificationType() {
    const { data } = await $http.get(apiList.allNotificationTypes);
    notificationTypeOpts.value = data.map((item) => ({
      label: item.name,
      value: item.type,
    }));
  }

  async function getAllNotificationTemplate() {
    const { data } = await $http.post(apiList.notificationPage, {
      page: 1,
      pageSie: 0,
      templateType: "custom",
      status: 1,
    });
    notificationTemplateOpts.value = data;
  }

  onMounted(() => {
    getAllNotificationType();
    getAllNotificationTemplate();
  });

  return {
    notificationTemplateType,
    notificationTemplateTypeOpts,
    notificationTypeOpts,
    notificationTemplateOpts,
  };
};
