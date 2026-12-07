<template>
  <kui-form ref="formRef" :model="state.formState" :items="items">
    <!-- <kui-form-item label="区域" prop="projectInfo.shortName" :required="true">
      <kui-input prop="projectInfo.shortName"></kui-input>
    </kui-form-item> -->
  </kui-form>
</template>

<script lang="ts" setup>
  import { reactive, onMounted, ref } from "vue";

  // Mock数据
  const mockAreaData = [
    {
      id: "1",
      label: "华东地区",
      children: [
        {
          id: "1-1",
          label: "上海",
        },
        {
          id: "1-2",
          label: "江苏",
          children: [
            {
              id: "1-2-1",
              label: "南京",
            },
            {
              id: "1-2-2",
              label: "苏州",
            },
          ],
        },
      ],
    },
    {
      id: "2",
      label: "华北地区",
      children: [
        {
          id: "2-1",
          label: "北京",
        },
        {
          id: "2-2",
          label: "天津",
        },
      ],
    },
  ];

  const mockDetailData = {
    areaId: "",
  };

  const state = reactive({
    formState: {
      areaId: "",
      projectInfo: {
        shortName: "项目A",
      },
    },
    tag: 1,
    tAreaOptions: [],
  });

  const items = [
    {
      label: "区域",
      prop: "projectInfo.shortName",
      required: true,
    },
  ];

  const tAreaOptions = ref([]);

  const queryAreaDataList = () => {
    // 使用 mock 数据替代接口请求
    tAreaOptions.value = mockAreaData;
  };

  const queryDetail = () => {
    // 使用 mock 数据替代接口请求
    state.formState.areaId = mockDetailData.areaId;
  };

  onMounted(() => {
    queryAreaDataList();
    queryDetail();
  });

  // onMounted(() => {});
</script>
