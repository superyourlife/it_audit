<!-- 菜单底部 切换空间 -->
<template>
  <kui-popover
    v-model:visible="popoverVis"
    placement="top-start"
    :width="272"
    offset="6"
    :show-arrow="false"
  >
    <template #reference>
      <div
        ref="triggerRef"
        :class="['bottom-trigger_left', { 'is-active': popoverVis }]"
        @click="popoverVis = !popoverVis"
      >
        <!-- 个人空间 -->
        <div v-if="currentSpace.spaceType == '0'" class="user-name">
          <img src="/@/assets/images/person.png" width="14" />
        </div>
        <!-- 团队空间 -->
        <div v-else :class="['team-name', `color-${currentSpace.colorIndex}`]">
          {{ currentSpace.spaceName?.substring(0, 1) }}
        </div>
        <div class="team-change">
          <kui-icon><Swap /></kui-icon><span class="ml-6px">切换</span>
        </div>
      </div>
    </template>
    <template #default>
      <kui-scrollbar ref="contentRef" :maxHeight="485">
        <div class="person" v-on-click-outside="onClickOutsideHandler">
          <div class="title-wrapper">
            <div class="title-wrapper_left">个人</div>
          </div>
          <div
            :class="[
              'list-item',
              { 'is-active': currentSpace.spaceCode == space.personal.spaceCode },
            ]"
            @click="() => handleChange()"
          >
            <div class="user-name">
              <img src="/@/assets/images/person.png" width="14" />
            </div>
            <div class="capacity">
              <div class="capacity-title">
                <div class="capacity-title_left ">{{ space.personal.spaceName }}</div>
                <div class="capacity-title_right fontSize-12px">
                  {{space.personal.spaceUsedSize}}/{{
                    space.personal.spaceTotalSize
                  }}
                </div>
              </div>
              <kui-progress :percentage="space.personal.spaceUsedPercent" :label="false" :show-text="false" :stroke-width="3" />
            </div>
            <div class="current-icon">
              <img src="/@/assets/images/choose.svg" />
            </div>
          </div>
        </div>
        <div class="team">
          <div class="title-wrapper">
            <div class="title-wrapper_left">
              团队
              <span class="ml-6px color-#00000052">{{ space.team.length }}</span>
            </div>
            <div class="title-wrapper_right">
              <kui-button type="text" :icon="Plus" color="#0066ff" @click="handleCreateSpace"
                >创建团队</kui-button
              >
            </div>
          </div>
          <div
            v-for="(team, index) in space.team"
            :key="team.spaceCode"
            :class="['list-item', { 'is-active': currentSpaceIndex == index }]"
            @click="() => handleChange(team, index)"
          >
            <div :class="['team-name', `color-${index % 4}`]">{{
              team.spaceName?.substring(0, 1)
            }}</div>
            <div class="capacity">
              <div class="capacity-title">
                <div :title="team.spaceName" class="capacity-title_left truncate w-85px"> {{ team.spaceName }}</div>
                <div class="capacity-title_right flex items-center">
                  <span
                    :class="{ 'color-#F04730FF': team.spaceTotalSize - team.spaceUsedSize < 50 }"
                  >
                    {{ team.spaceUsedSize}}
                  </span>
                  <span>/{{ team.spaceTotalSize}}</span>
                </div>
              </div>
              <kui-progress
                :status="500 - team.spaceUsedSize < 50 ? 'exception' : ''"
                :percentage="team.spaceUsedPercent"
                :label="false"
                :show-text="false"
                :stroke-width="3"
              />
            </div>
            <div class="current-icon">
              <img src="/@/assets/images/choose.svg" />
            </div>
            <div class="setting-icon">
              <img src="/@/assets/images/setting.svg" />
            </div>
          </div>
        </div>
      </kui-scrollbar>
    </template>
  </kui-popover>
  <div class="bottom-trigger_right">
    <div class="capacity">
      <div class="text-12px color-#8b93b0 mb-4px">
        {{ currentSpace.spaceUsedSize}}/{{
          currentSpace.spaceTotalSize
        }}
      </div>
      <kui-progress :percentage="currentSpace.spaceUsedPercent" :label="false" :show-text="false" :stroke-width="2" />
    </div>
    <div class="color-#C27316FF">扩容</div>
  </div>
  <kui-dialog title="创建团队" v-model="visible">
    <template #default>
      <kui-input length="64"  v-model="spaceName" placeholder="请输入团队名称" autofocus class="w-[80%] ml-24px " />
    </template>
    <template #footer>
      <kui-button-group :btns="btns" />
    </template>
  </kui-dialog>
</template>
<script lang="ts" setup>
  import { Swap, Plus } from "@szkingdom.koca/icons-vue";
  import { ref, onMounted,inject, getCurrentInstance, reactive, nextTick, computed } from "vue";
  import { vOnClickOutside } from "@vueuse/components";
  import ApiList from "/@/projects/admin-file-manage-new/url.config.ts";
  import { useSystemStore } from "/@/store/system";
  const emit = defineEmits(["defauleSpaceClick"]);
  interface Space {
    spaceCode: string;
    spaceName: string;
    spaceType: string;
    spaceTotalSize: string;
    spaceUsedSize: string;
  }

  const { $http } = getCurrentInstance()?.proxy;
  const { getAllSpace, getSpaceItem, createSpace } = ApiList;
  const systemStore = useSystemStore();
  const currentSpace = computed(() => systemStore.currentSpace);
  const currentSpaceIndex = ref(-1);
  const popoverVis = ref(false);
  const setTreeDefaultExpand = inject("setTreeDefaultExpand")
  const space = reactive<{
    personal: Space;
    team: Space[];
  }>({
    personal: {},
    team: [],
  });

  const handleChange = (team = null, index) => {
    currentSpaceIndex.value = index;
    const colorIndex = currentSpaceIndex.value % 4;
    const _space = team ? team : space.personal;
    systemStore.currentSpace = Object.assign(_space, {
      colorIndex,
    });
    nextTick(() => {
      querySpaceItem();
      systemStore.currentComponent = team?"team":"personal";
      popoverVis.value = false;
      setTimeout(()=>{
        emit("defauleSpaceClick")
      },500)
    });
  };

  const triggerRef = ref();
  const contentRef = ref();
  const onClickOutsideHandler = [
    () => {
      popoverVis.value = false;
    },
    { ignore: [triggerRef, contentRef] },
  ];

  // 获取所有空间列表
  const queryAllSpace = async () => {
    const {
      data: { personalSpaceInfo = {}, publicSpacesInfoList = [] },
    } = await $http.post(getAllSpace, {});
    Object.assign(space, {
      personal: personalSpaceInfo,
      team: publicSpacesInfoList,
    });

    if (!systemStore.currentSpace || JSON.stringify(systemStore.currentSpace) == "{}")
      systemStore.currentSpace = space.personal;
    nextTick(() => {
      querySpaceItem();
    });
  };

  // 获取空间下 项目/文件夹列表以及预览列表
  const querySpaceItem = async () => {
    const { spaceCode, spaceName } = currentSpace.value;
    const { data } = await $http.post(getSpaceItem, { spaceCode, spaceName });
    const res = await $http.post(ApiList.listAllFilesByProject,{spaceCode})
    systemStore.currentSpacePreList= res.data;
    Object.assign(systemStore.currentSpace, data);
  };

  const visible = ref(false);
  const spaceName = ref("");
  const btns = computed(() => [
    {
      text: "取消",
      type: "default",
      click: () => {
        visible.value = false;
      },
    },
    {
      text: "确认",
      disabled: !spaceName.value,
      click: handleOk,
    },
  ]);
  const handleCreateSpace = () => {
    visible.value = true;
    spaceName.value = "";
  };
  const handleOk = async () => {
    await $http.post(createSpace, {
      spaceName: spaceName.value,
    });
    visible.value = false;
    queryAllSpace();
  };
  const refreshTeam = async(defauleClickSpace=false,row,isParentNode) => {
      await querySpaceItem();
      // 点击空间
      // defauleClickSpace=true  默认点击空间
      if(defauleClickSpace) emit("defauleSpaceClick")
      if(row){
        setTreeDefaultExpand(row,isParentNode)
      }
  };
  onMounted(() => {
    queryAllSpace();
  });
  defineExpose({
    refreshTeam
  });
</script>
<style lang="scss" setup>
  .bottom-trigger_left {
    display: flex;
    align-items: center;
    justify-content: space-between;
    width: 93px;
    height: 36px;
    padding: 0 6px;
    border-radius: 4px;
    cursor: pointer;
    .team-change {
      display: flex;
      align-items: center;
      color: rgba(0, 0, 0, 0.4);
    }
    &:hover,
    &.is-active {
      background: #dce5f3;
    }
  }
  .bottom-trigger_right {
    display: flex;
    align-items: center;
    justify-content: space-between;
    width: 160px;
    height: 34px;
    padding: 0 5px;
    background: linear-gradient(154deg, #e7e9ff 0%, #eaf9ff 48%, #d4edfb 97%);
    border: 1px solid #ffffff;
    border-radius: 4px;
    box-shadow: 0px 0px 5px 0px rgba(201, 214, 240, 0.41);
  }
</style>
<style lang="scss">
  .el-popper.kui-popper {
    padding: 0 0 12px 0 !important;
    list-style: none;
    .title-wrapper {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 14px;
      line-height: 14px;
      &_left {
        font-weight: bold;
      }
      &_right {
        .kui-button {
          height: unset;
          padding: 0 !important;
        }
      }
    }
    .list-item {
      position: relative;
      display: flex;
      align-items: center;
      width: 252px;
      height: 70px;
      margin: 0 10px;
      background-image: url("/@/assets/images/space.png"),
        linear-gradient(180deg, rgba(237, 238, 244, 0.82), #ffffff);
      border: 1.5px solid #ffffff;
      border-radius: 6px;
      background-size: 100% 100%;
      box-shadow: 0px 0px 10px 0px rgba(213, 218, 226, 0.5);
      cursor: pointer;
      .current-icon,
      .setting-icon {
        display: none;
        position: absolute;
      }
      .current-icon {
        top: 0;
        right: 0;
      }
      .setting-icon {
        right: 12px;
        bottom: 7px;
      }
      &.is-active {
        .current-icon {
          display: block;
        }
      }
      &:hover {
        .setting-icon {
          display: block;
        }
      }
      &.is-active,
      &:hover {
        border: 1px solid #0066ff;
      }
      .team-name,
      .user-name {
        margin: 0 12px;
      }
      .capacity {
        flex-grow: 1;
        margin-right: 16px;
        .capacity-title {
          display: flex;
          justify-content: space-between;
          margin-bottom: 14px;
          &_left {
            font-weight: 500;
            font-family: PingFang SC, PingFang SC-Regular;
            font-size: 13px;
            color: rgba(0, 0, 0, 0.94);
          }
          &_right {
            font-size: 10px;
            color: #6c7481;
          }
        }
      }
      + .list-item {
        margin-top: 12px;
      }
    }
    .el-progress.kui-progress {
      width: 160px;
      .el-progress-bar__outer {
        background: #cfdce8;
      }
    }
  }
  @mixin name-block {
    width: 28px;
    height: 28px;
    border-radius: 4px;
    text-align: center;
    line-height: 28px;
    color: #fff;
    font-weight: 500;
  }
  .team-name {
    @include name-block;
    &.color-0 {
      background: #7e4aeb;
    }
    &.color-1 {
      background: #4471f7;
    }
    &.color-2 {
      background: #4dac99;
    }
    &.color-3 {
      background: #8bae4e;
    }
  }
  .user-name {
    @include name-block;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #5ebef6;
  }
</style>
