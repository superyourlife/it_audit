import { defineComponent, reactive, watch } from "vue";
import apiList from "/@/projects/admin-workflow-new/url.config";
export default defineComponent({
    name: "UserList",
    props: {
        modelValue: {
            type: Array,
            default: () => [],
        },
        range: {
            type: Array,
            default: () => [],
        }
    },
    emits: ["update:modelValue"],
    setup(props, { emit }) {
        const { $http } = getCurrentInstance()?.proxy!;
        const visible = computed({
            get() {
                return props.modelValue;
            },
            set(val) {
                emit("update:modelValue", val);
            }
        });
        const state = reactive({
            dataObj: {
                data: [],
                total: 0,
                pageNum: 1,
                pageSize: 10,
            }

        });
        const items = [
            {
                label: "姓名",
                prop: "userName"
            },
            // {
            //     label: "角色",
            //     prop: "rolename"
            // },
            {
                label: "部门",
                prop: "depName"
            }
        ]
        const getTableData = async () => {
            const res = await $http.post(apiList.userPage, {
                userIds: props.range.filter((item) => item.groupType === 'u'),
                roleIds: props.range.filter((item) => item.groupType === 'r'),
                depIds: props.range.filter((item) => item.groupType === 'o'),
            });
            // state.dataObj.data = res.data || [];
            // state.dataObj.total = res.data?.length || 0;
            state.dataObj = {
                data: res.data || [],
                total: res.data?.length || 0,
                pageNum: 1,
                pageSize: 10,
            }
        }
        watch(() => props.modelValue, (value) => {
            if (value) {
                getTableData()
            }
        });
        return () => {
            return <kui-dialog title="人员详情" v-model={visible.value} width="800px" height="590px" show-cancel-btn={false}>
                <kui-table-page dataObj={state.dataObj} items={items}></kui-table-page>
            </kui-dialog>
        };
    },
});