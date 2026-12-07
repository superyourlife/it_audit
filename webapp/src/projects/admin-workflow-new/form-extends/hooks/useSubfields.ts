import { setValueByPath } from "../../form-designer/packages/form-lib/hooks/use-linkage/utils";

export function useSubfields(props) {
    const { subFields } = props;
    if (typeof subFields === "string") {
        // 字符串，说明是设计态，需要转为对象并设置默认值
        const subFiledsList = JSON.parse(subFields);
        const authMap: any = {};
        subFiledsList.forEach((item) => {
            setValueByPath(authMap, item.prop, {
                display: true,
                editable: true,
            });
        });
        return authMap;
    }
}