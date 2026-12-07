import { defineComponent } from "vue";
import s from "./index.module.scss";
import ModifyTask from "../modify-task";
import apiList from "/@/projects/admin-workflow-new/url.config";
import UserSelector from "/@/projects/admin-workflow-new/flow-designer/components/user-selector";
import { useIntervention } from "./hooks/use-intervention";
import { useNotification } from "./hooks/use-notification";
export default defineComponent({
  name: "InterventionCard",
  components: {
    ModifyTask,
    UserSelector,
  },
  props: {
    operation: String,
    process: Object,
    showCurrentNode: {
      type: Boolean,
      default: true,
    },
    isAdmin: Boolean,
  },
  setup(props, { expose }) {
    const { $http, $message } = getCurrentInstance()?.proxy!;
    const modifyTaskRef = ref(null);
    const allUserTasks = ref([]);
    const {
      formRef,
      operateOps,
      starterUserName,
      model,
      processInfo,
      handleModifyStartUser,
      handlePendProcess,
      handleActiveProcess,
      handleVetoProcess,
      handleJumpProcess,
      handleResetModel,
      handleModifyAssignee,
      handleAssignPrivilegedUser,
      handleModifyProcessData,
    } = useIntervention(props);

    const {
      notificationTypeOpts,
      notificationTemplateOpts,
      notificationTemplateType,
      notificationTemplateTypeOpts,
    } = useNotification(props);

    const activityName = computed(() => props.process?.activityName);

    // watch(() => props.process?.processInstanceId, getProcessInfo);
    // watch(() => props.process?.processDefinitionId, getAllUserTasks);

    watch(
      () => props.operation,
      (val) => {
        if (val) {
          model.value.operate = val;
        }
      },
      {
        immediate: true,
      },
    );

    function init() {
      getProcessInfo();
      getAllUserTasks(props.process);
    }

    async function getProcessInfo() {
      const { data } = await $http.get(apiList.processInstanceDetail, {
        processInstanceId: props.process?.processInstanceId,
      });
      processInfo.value = Object.assign({}, props.process, data);
      // 初始化表单数据
      model.value.privilegedUsers = processInfo.value.processInstanceInfo?.privilegedUsers ?? [];
    }

    async function getAllUserTasks(process) {
      const { data } = await $http.get(apiList.getAllUserTask, {
        procDefId: props.process?.processDefinitionId,
      });
      allUserTasks.value = data.filter((item) => item.activityId !== process.activityId);
    }

    function validateForm(): Promise<{ valid: boolean; fields: any }> {
      return new Promise((resolve) => {
        formRef.value?.validate((valid, fields) => {
          resolve({ valid, fields });
        });
      });
    }

    async function submit() {
      const { valid, fields } = await validateForm();
      if (!valid) {
        formRef.value?.scrollToField(Object.keys(fields)[0]);
        $message.warning("表单校验失败");
        throw new Error("表单校验失败");
      }
      switch (model.value.operate) {
        case "pendProcess":
          await handlePendProcess();
          break;
        case "activeProcess":
          await handleActiveProcess();
          break;
        case "changeTask":
          await handleModifyAssignee();
          break;
        case "changeStarter":
          await handleModifyStartUser();
          break;
        case "veto":
          await handleVetoProcess();
          break;
        case "jump":
          await handleJumpProcess();
          break;
        case "assignPrivilegedUser":
          await handleAssignPrivilegedUser();
          break;
        case "modifyProcessData":
          await handleModifyProcessData();
          break;
        default:
          break;
      }
      // $message.success("操作成功");
      // emit("update");
      // handleBack();
    }

    function reset() {
      handleResetModel();
      modifyTaskRef.value?.reset();
    }

    function getFormModel() {
      return model.value;
    }

    expose({
      init,
      submit,
      reset,
      getFormModel,
    });

    return () => (
      <kui-form
        class={s["intervention-card"]}
        ref={formRef}
        inline={false}
        label-width={100}
        model={model.value}
      >
        <kui-scrollbar>
          {!props.operation ? (
            <kui-field title="操作">
              <kui-form-item class={s["without-label"]}>
                <kui-radio-group
                  v-model={model.value.operate}
                  options={operateOps.value}
                  border
                ></kui-radio-group>
              </kui-form-item>
            </kui-field>
          ) : null}
          <kui-field title="当前步骤" v-show={props.showCurrentNode}>
            <kui-form-item label="当前节点">
              <span class="activity-name">{activityName.value}</span>
            </kui-form-item>
            <kui-form-item
              v-show={["jump"].includes(model.value.operate)}
              required={["jump"].includes(model.value.operate)}
              prop="desActivityId"
              label="目标节点"
            >
              <kui-select
                options={allUserTasks.value}
                v-model={model.value.desActivityId}
                label-key="activityName"
                value-key="activityId"
                clearable
              ></kui-select>
            </kui-form-item>
            <kui-form-item
              v-show={["changeStarter"].includes(model.value.operate)}
              label="原拟稿人"
            >
              <span class="activity-name">{starterUserName.value}</span>
            </kui-form-item>
            <kui-form-item
              v-show={["changeStarter"].includes(model.value.operate)}
              label="新拟稿人"
              prop="newStartUser"
              required={["changeStarter"].includes(model.value.operate)}
            >
              <user-selector v-model={model.value.newStartUser} max={1}></user-selector>
            </kui-form-item>
            <kui-form-item
              prop="privilegedUsers"
              label="指派特权人"
              v-show={model.value.operate === "assignPrivilegedUser"}
              required={model.value.operate === "assignPrivilegedUser"}
            >
              <user-selector v-model={model.value.privilegedUsers}></user-selector>
            </kui-form-item>
          </kui-field>
          <kui-field v-show={["changeTask"].includes(model.value.operate)} title="执行情况">
            <ModifyTask
              ref={modifyTaskRef}
              v-model={model.value.updateTasks}
              process-info={processInfo.value}
            />
          </kui-field>
          <kui-field title="通知">
            <kui-form-item label="通知方式">
              <kui-checkbox-group
                v-model={model.value.notificationTypes}
                options={notificationTypeOpts.value}
              ></kui-checkbox-group>
            </kui-form-item>
            <kui-form-item label="通知模板类型" v-show={model.value.notificationTypes?.length}>
              <kui-radio-group
                v-model={notificationTemplateType.value}
                options={notificationTemplateTypeOpts}
              ></kui-radio-group>
            </kui-form-item>
            <kui-form-item
              label="通知模板"
              required={
                !!(
                  model.value.notificationTypes?.length &&
                  notificationTemplateType.value === "CUSTOM"
                )
              }
              prop="notificationCode"
              v-show={
                model.value.notificationTypes?.length && notificationTemplateType.value === "CUSTOM"
              }
            >
              <kui-select
                options={notificationTemplateOpts.value}
                v-model={model.value.notificationCode}
                label-key="name"
                value-key="code"
                fit-input-width
                clearable
              ></kui-select>
            </kui-form-item>
          </kui-field>
          <kui-field
            title="处理意见"
            class={s["required-field"]}
            v-show={
              !["changeStarter", "assignPrivilegedUser", "modifyProcessData"].includes(
                model.value.operate,
              )
            }
          >
            <kui-form-item
              label={"处理意见"}
              class={s["without-label"]}
              required={
                !["changeStarter", "assignPrivilegedUser", "modifyProcessData"].includes(
                  model.value.operate,
                )
              }
              prop="comment"
            >
              <kui-input
                v-model={model.value.comment}
                type="textarea"
                rows={5}
                placeholder="请输入处理意见"
              ></kui-input>
            </kui-form-item>
          </kui-field>
        </kui-scrollbar>
      </kui-form>
    );
  },
});
