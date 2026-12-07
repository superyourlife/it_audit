import { Play } from "@szkingdom.koca/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { defineComponent, computed, unref } from "vue";
import { useSubjectContext } from "../../views/subject-edit/subject-context-provider";
import EditableComponent from "../editable-component";
import "./index.scss";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "CommonQueryDrawer",
  props: {
    title: {
      type: String,
      default: "",
    },
    modelValue: {
      type: Boolean,
      default: false,
    },
    beforeClose: {
      type: Function,
    },
    saveDisable: {
      type: Boolean,
      default: false,
    },
  },
  emits: ["update:modelValue", "title-change", "excute", "save"],
  setup(props, { emit, slots }) {
    const { t } = useI18n();
    const { subjectInstance } = useSubjectContext();
    const visible = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });

    const onSave = () => {
      const currentQuery = unref(subjectInstance)?.activeQuery!;

      if (!currentQuery.isRoot) {
        const joinFields = currentQuery.data.joinFields;
        if (!joinFields?.length) {
          ElMessage.warning(t("reportSubject.commonQueryDrawer.joinRelationRequired"));
          return;
        }

        const existNullFieldValue = joinFields.some((i) => !i.currFieldValue || !i.preFieldValue);

        if (existNullFieldValue) {
          ElMessage.warning(t("reportSubject.commonQueryDrawer.joinRelationIncomplete"));
          return;
        }
      }

      emit("save");
    };

    const onExcute = () => {
      emit("excute");
    };

    const onBeforeClose = (done) => {
      const query = unref(subjectInstance)?.activeQuery!;
      const queryId = query.data.id;

      const doClose = () => {
        unref(subjectInstance)?.activeQuery?.revertToBackup();
        unref(subjectInstance)?.setActiveQuery(null);

        // 删除新创建但没有保存过的节点
        if (!query?.hasSave && !unref(subjectInstance)?.isBackendQuery(queryId)) {
          unref(subjectInstance)?.updateGraph("delete-node", queryId);
          unref(subjectInstance)?.deleteQuery(queryId);
        }
        done();
      };

      if (props.beforeClose && (props.beforeClose as Function)()) {
        ElMessageBox.confirm(t("reportSubject.commonQueryDrawer.confirmAbandon"))
          .then(() => {
            doClose();
          })
          .catch(() => {});
      } else {
        doClose();
      }
    };

    return () => {
      return (
        <kui-drawer
          v-model={visible.value}
          size='90%'
          class='common-query-drawer'
          direction='btt'
          before-close={onBeforeClose}
          destroy-on-close
          v-slots={{
            header() {
              return (
                <div class='drawer-header'>
                  <div class='title'>
                    <EditableComponent
                      value={props.title}
                      maxlength={32}
                      onChange={(val) => emit("title-change", val)}
                    >
                      <div class='label'>{props.title}</div>
                    </EditableComponent>
                  </div>
                  <div class='btns'>
                    <kui-button
                      type='default'
                      icon={Play}
                      onClick={onExcute}
                    >
                      {t("reportSubject.commonQueryDrawer.run")}
                    </kui-button>
                    <kui-button
                      disabled={props.saveDisable}
                      onClick={onSave}
                    >
                      {t("reportSubject.commonQueryDrawer.save")}
                    </kui-button>
                  </div>
                </div>
              );
            },
          }}
        >
          {slots.default?.()}
        </kui-drawer>
      );
    };
  },
});
