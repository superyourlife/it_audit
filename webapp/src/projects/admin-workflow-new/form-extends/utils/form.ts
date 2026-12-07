import { KuiFormContext, kuiFormKey, getByPath, setByPath } from "@szkingdom.koca/ui";
const LC_CTX_KEY = "$LC_CTX_KEY$";

export const useForm = (props) => {
    const form = inject(kuiFormKey, {} as KuiFormContext);
    const val = computed<any>({
        get() {
            if (props.prop && form && form.model) {
                return getByPath(form.model, props.prop);
            }
            return "";
        },
        set(val) {
            if (props.prop && form && form.model) {
                setByPath(form.model, props.prop, val);
            }
        },
    });
    return {
        form,
        val,
    };
};

export const useProcess = () => {
    const ctx = inject(LC_CTX_KEY);
    return {
        processInfo: ctx?.state?.__PROCESS_INFO__,
        ctx,
    };
};