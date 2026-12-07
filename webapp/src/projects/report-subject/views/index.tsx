import { defineComponent, ref } from "vue";
import { usePageContext } from "@szkingdom.koca/template/hooks";
import { debounce } from "lodash-es";
import SubjectTree from "./subject-tree";
import SubjectConfigue from "./subject-configue";
import SubjectEdit from "./subject-edit";
import "./index.scss";
import { NodeTypes } from "./subject-tree/types";
import { queryDicts } from "../service";
import dataMigration from "./data-migration";
import { useI18n } from "@szkingdom.koca/template/hooks";

function useDicts() {
  const dicts = ref({});

  onBeforeMount(async () => {
    dicts.value = await queryDicts();
  });
  provide("GLOBAL_DICTS", dicts);
}

export default defineComponent({
  name: "SubjectIndex",
  components: {
    dataMigration,
  },
  setup() {
    const { t } = useI18n();
    const { contentHeight } = usePageContext();

    const treeRef = ref();
    const subjectConfigueRef = ref();
    const subjectEditRef = ref();
    const filterValue = ref("");
    const currentSubjectNode = ref<any>();
    const subjectConfRenderKey = ref(Math.random());
    const showExport = ref(false);

    const treeHeight = computed(() => {
      return contentHeight.value - 80;
    });

    const onNodeClick = (node) => {
      if (node.type === NodeTypes.SUBJECT && currentSubjectNode.value?.id !== node.id) {
        currentSubjectNode.value = node;
        subjectConfRenderKey.value = Math.random();
      }
    };

    const onCreateSubject = (groupId) => {
      subjectEditRef.value?.createSubject(groupId);
    };

    const onEditSubject = (id) => {
      subjectEditRef.value?.editSubject(id);
    };

    const onDeleteSubject = (id) => {
      if (currentSubjectNode.value?.id === id) {
        currentSubjectNode.value = null;
      }
    };

    const onRenameSuccess = (id, newName) => {
      if (currentSubjectNode.value?.id === id) {
        currentSubjectNode.value.subjectName = newName;
      }
    };

    const onSuccess = () => {
      treeRef.value?.refreshTree();
      subjectConfigueRef.value?.refresh();
    };

    watch(
      filterValue,
      debounce((nv) => {
        treeRef.value?.filter(nv);
      }, 200)
    );

    useDicts();

    const btns = [
      {
        text: t("reportSubject.indexView.exportMeta"),
        type: "text",
        icon: "kui-icon-export",
        size: "small",
        click() {
          showExport.value = true;
        },
      },
    ];

    const handleCurrentNodeChangeInner = (node) => {
      // 更新树中的节点数据
      treeRef.value?.updateNodeInTree(node.id, node);
    };

    return () => {
      return (
        <page-wrapper
          class="rs-home"
          fixedHeight
          contentFullHeight
        >
          <kui-layout
            is-block
            main-not-block
            aside-width="300px"
          >
            {{
              aside() {
                return (
                  <kui-field
                    class="main-field-area"
                    title={t("reportSubject.indexView.subjectsTitle")}
                    hairline={false}
                    height="100%"
                    btns={btns}
                  >
                    <div style={`height: ${treeHeight.value}px`}>
                      <SubjectTree
                        ref={treeRef}
                        tree-height={treeHeight.value}
                        onNodeClick={onNodeClick}
                        onCreateSubject={onCreateSubject}
                        onEditSubject={onEditSubject}
                        onDeleteSubject={onDeleteSubject}
                        onRenameSuccess={onRenameSuccess}
                      />
                      <SubjectEdit
                        ref={subjectEditRef}
                        onSuccess={onSuccess}
                      />
                    </div>
                  </kui-field>
                );
              },
              default() {
                return (
                  <kui-layout
                    is-block
                    main-not-block={false}
                    drag={false}
                    class="rs-configure-layout"
                    header-not-block
                  >
                    {{
                      header() {
                        return (
                          <kui-u-title default-img-type="1">
                            {{
                              default: () => {
                                return (
                                  <div>{currentSubjectNode.value ? currentSubjectNode.value.subjectName : ""}</div>
                                );
                              },
                            }}
                          </kui-u-title>
                        );
                      },
                      default() {
                        return currentSubjectNode.value ? (
                          <SubjectConfigue
                            ref={subjectConfigueRef}
                            key={subjectConfRenderKey.value}
                            detail={currentSubjectNode.value}
                            onUpdate:detail={handleCurrentNodeChangeInner}
                          />
                        ) : (
                          <kui-empty
                            class="home-empty"
                            image={true}
                            empty-text={t("reportSubject.indexView.selectSubjectEmpty")}
                          />
                        );
                      },
                    }}
                  </kui-layout>
                );
              },
            }}
          </kui-layout>
          <data-migration v-model={showExport.value}></data-migration>
        </page-wrapper>
      );
    };
  },
});
