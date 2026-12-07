package com.szkingdom.module.dataReport.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.szkingdom.koca.core.exception.BizException;
import org.apache.commons.lang3.StringUtils;

public final class InternetResourceFormData {

    private InternetResourceFormData() {
    }

    /** 将历史平铺列表拆成两组独立明细，保留每组的原始顺序。 */
    public static JsonNode normalize(JsonNode data) {
        if (data == null || !data.isArray()) {
            return data;
        }
        ObjectNode form = JsonNodeFactory.instance.objectNode();
        ArrayNode addresses = form.putArray("exitAddresses");
        ArrayNode domains = form.putArray("mainDomain");
        for (JsonNode row : data) {
            if (row.isNull()) {
                continue;
            }
            if (!row.isObject()) {
                throw new BizException("200001", "互联网资源信息明细应为对象");
            }
            String address = legacyText(row, "addressSegment");
            String remark = legacyText(row, "addressRemark");
            if (StringUtils.isNotBlank(address) || StringUtils.isNotBlank(remark)) {
                addresses.addObject().put("addressSegment", address).put("addressRemark", remark);
            }
            String domain = legacyText(row, "mainDomain");
            if (StringUtils.isNotBlank(domain)) {
                domains.add(domain);
            }
        }
        return form;
    }

    private static String legacyText(JsonNode row, String field) {
        JsonNode value = row.path(field);
        if (!value.isMissingNode() && !value.isNull() && !value.isValueNode()) {
            throw new BizException("200001", "互联网资源信息字段应为字符串：" + field);
        }
        return value.asText("");
    }
}
