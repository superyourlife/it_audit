import { getCurrentInstance } from "vue"
import apiList from '/@/projects/admin-workflow-new/url.config'
export const useComponentGroup = () => {

  const { $http, $message, $confirm } = getCurrentInstance()?.proxy!

  const groupList = ref<{label: string, value: number}[]>([])

  const groupDialogPageRef = ref(null)

  const groupDialogPageProps = reactive({
    model: {
      groupName: '',
      groupCode: '',
    },
    items: [
      {
        prop: 'groupName',
        label: '名称',
        required: true,
        itemWidth: '100%',
        colspan: 1,
      },
      {
        prop: 'groupCode',
        label: '代码',
        required: true,
        itemWidth: '100%',
        colspan: 1,
      },
    ]
  })

  async function handleQueryGroup() {
    const { data } = await $http.get(apiList.pageSectionGroup)
      groupList.value = [
        { label: '默认分组', value: -1 },
        ...data[0].children
      ]
  }

  function handleCreateGroup() {
    groupDialogPageRef.value?.showAddDialog(async (data) => {
      await $http.post(apiList.createSectionGroup, {...data, parentId: -1})
      $message.success('新增成功')
      handleQueryGroup()
      groupDialogPageRef.value?.hideDialog()
    }, () => {
      groupDialogPageRef.value?.hideDialog()
    })
  }
  
  function handleDeleteGroup(item) {
    $confirm(`确认删除分组【${item.label}】吗？`, '提示', { type: 'warning' }).then(async () => {
      await $http.post(apiList.deleteSectionGroup, { id: item.value })
      $message.success('删除成功')
      handleQueryGroup()
    }).catch(_ => {

    })
  }
  
  function handleUpdateGroup(item) {
    groupDialogPageRef.value.showUpdateDialog({groupName: item.label,groupCode: item.code }, async (data) => {
      await $http.post(apiList.updateSectionGroup, {id: item.value,parentId: -1,  ...data})
      $message.success('更新成功')
      handleQueryGroup()
      groupDialogPageRef.value.hideDialog()
    }, () => {
      groupDialogPageRef.value.hideDialog()
    })
  }

  return {
    groupList,
    groupDialogPageRef,
    groupDialogPageProps,
    handleQueryGroup,
    handleCreateGroup,
    handleDeleteGroup,
    handleUpdateGroup
  }
}