package com.szkingdom.module.dataReport.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.dto.form.OrgBasicInfoDTO;
import com.szkingdom.module.dataReport.http.InvalidFormsException;
import com.szkingdom.module.dataReport.http.ReportDictionaries;
import com.szkingdom.module.dataReport.http.vo.HttpReport.Form;
import com.szkingdom.module.dataReport.http.vo.HttpReport.Problem;
import com.szkingdom.module.dataReport.service.IndicatorDataService;
import com.szkingdom.module.dataReport.util.IndicatorReportExportConfigUtil;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.*;

import static com.szkingdom.module.dataReport.constant.DataReportCategoryConstants.*;

/** 直接校验 JSON，复用导入使用的 DTO 提交规则，保留原请求下标。 */
@Component
@RequiredArgsConstructor
public class HttpFormValidator {
    private final IndicatorReportRecordServiceImpl reports;
    private final ReportDictionaries dictionaries;
    private final IndicatorDataService data;
    private final ObjectMapper mapper = new ObjectMapper();

    Map<String, JsonNode> validate(List<Form> forms, OrgBasicInfoDTO org, Set<String> scope,
                                   Map<String, JsonNode> base) throws JsonProcessingException {
        Map<String, JsonNode> changes = new LinkedHashMap<>();
        Map<String, String> paths = new LinkedHashMap<>();
        List<Problem> errors = new ArrayList<>();
        for (int i = 0; i < forms.size(); i++) {
            Form form = forms.get(i);
            String code = form == null ? null : StringUtils.trimToNull(form.categoryCode());
            String path = "forms[" + i + "]";
            if (code == null || CATEGORY_CUSTOM_FORM.equals(code) || !scope.contains(code)) {
                errors.add(problem(code, path + ".categoryCode", null, "TASK_SCOPE", "表单代码为空或不在当前任务可报送范围内"));
                continue;
            }
            if (paths.putIfAbsent(code, path + ".data") != null) {
                errors.add(problem(code, path + ".categoryCode", null, "DUPLICATE", "表单代码重复"));
                continue;
            }
            JsonNode value = form.data();
            var config = IndicatorReportExportConfigUtil.getCategoryExportConfig(code);
            if (value == null || value.isNull() || value.isContainerNode() && value.isEmpty()) {
                errors.add(problem(code, path + ".data", null, "REQUIRED", "表单数据不能为空"));
            } else if (config == null || (config.listValue() ? !value.isArray() : !value.isObject())) {
                errors.add(problem(code, path + ".data", null, "FORMAT", "表单数据格式不正确，请按表单类型传入对象或数组"));
            } else {
                changes.put(code, IndicatorReportRecordServiceImpl.normalizeForm(code, value.deepCopy()));
            }
        }
        if (!errors.isEmpty()) throw new InvalidFormsException(errors);

        if (changes.containsKey(CATEGORY_ORG_BASIC)) {
            try {
                String info = reports.fillOrgBasicInfoFromOwner(changes.get(CATEGORY_ORG_BASIC), org);
                changes.put(CATEGORY_ORG_BASIC, mapper.readTree(info));
            } catch (IllegalArgumentException e) {
                errors.add(problem(CATEGORY_ORG_BASIC, paths.get(CATEGORY_ORG_BASIC), null, "FORMAT", "机构基本信息格式不正确"));
            }
        }
        if (changes.containsKey(CATEGORY_IMPORTANT_DATA)) {
            deriveCategories(changes.get(CATEGORY_IMPORTANT_DATA), paths.get(CATEGORY_IMPORTANT_DATA), errors);
        }
        changes.forEach((code, value) -> {
            var config = IndicatorReportExportConfigUtil.getCategoryExportConfig(code);
            String path = paths.get(code);
            if (value.isArray()) {
                for (int i = 0; i < value.size(); i++) {
                    validateRow(code, path + "[" + i + "]", value.get(i), config.targetType(), org.getOrgType(), errors);
                }
            } else {
                validateRow(code, path, value, config.targetType(), org.getOrgType(), errors);
            }
        });
        dictionaries.validate(org.getOrgCode(), changes, paths, errors);
        new HttpFormRelations(scope, base, changes, paths, errors).check();
        if (!errors.isEmpty()) throw new InvalidFormsException(errors);
        return changes;
    }

    private void deriveCategories(JsonNode rows, String path, List<Problem> errors) {
        Map<String, String> categories = new HashMap<>();
        for (int i = 0; i < rows.size(); i++) {
            if (!(rows.get(i) instanceof ObjectNode row)) continue;
            String name = row.path("name").textValue();
            if (StringUtils.isBlank(name)) continue;
            String category = categories.computeIfAbsent(name, data::getDataTypeByName);
            String supplied = row.path("category").asText("");
            if (StringUtils.isBlank(category) || !supplied.isBlank() && !supplied.equals(category)) {
                errors.add(problem(CATEGORY_IMPORTANT_DATA, path + "[" + i + "].category", "1100102",
                        "RELATION", "数据分类与数据名称不匹配"));
            } else {
                row.put("category", category);
            }
        }
    }

    private void validateRow(String code, String path, JsonNode node, Class<?> target, String orgType,
                             List<Problem> errors) {
        if (!node.isObject() || node.isEmpty() || hasNullElement(node)) {
            errors.add(problem(code, path, null, "FORMAT", "表单明细必须是非空对象，数组中不能包含空记录"));
            return;
        }
        IndicatorValidatable row;
        try {
            row = (IndicatorValidatable) mapper.treeToValue(node, target);
        } catch (JsonProcessingException ex) {
            if (ex instanceof JsonMappingException mapping) {
                for (var ref : mapping.getPath()) {
                    path += ref.getFieldName() == null ? "[" + ref.getIndex() + "]" : "." + ref.getFieldName();
                }
            }
            errors.add(problem(code, path, null, "FORMAT", "字段名称或类型不正确"));
            return;
        }
        for (var failure : ReportFieldValidation.collect(() -> row.validate("submit", orgType))) {
            Field field = locate(target, failure);
            var indicator = field == null ? null : field.getAnnotation(IndicatorCode.class);
            errors.add(problem(code, field == null ? path : path + "." + field.getName(),
                    indicator == null ? null : indicator.value(),
                    failure.message().contains("不能为空") ? "REQUIRED" : "VALIDATION", failure.message()));
        }
    }

    private static boolean hasNullElement(JsonNode node) {
        for (JsonNode child : node) {
            if (node.isArray() && child.isNull() || child.isContainerNode() && hasNullElement(child)) return true;
        }
        return false;
    }

    private Field locate(Class<?> target, ReportFieldValidation.Failure failure) {
        for (Field field : target.getDeclaredFields()) {
            Schema schema = field.getAnnotation(Schema.class);
            if (schema == null || schema.description().isEmpty()) continue;
            if (schema.description().equals(failure.field())
                    || failure.field() == null && failure.message().startsWith(schema.description())) return field;
        }
        return null;
    }

    static Problem problem(String code, String path, String indicator, String type, String message) {
        return new Problem(code, code == null ? null : categoryName(code), path, indicator, type, message);
    }
}
