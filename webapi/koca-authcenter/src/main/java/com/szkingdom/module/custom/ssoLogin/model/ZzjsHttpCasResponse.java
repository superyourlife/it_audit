package com.szkingdom.module.custom.ssoLogin.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

/**
 * 证网 CAS serviceValidate 返回的最外层对象。
 *
 * <p>虽然 CAS 协议通常以 XML 描述返回结构，但中证技术 HTTP 接口实际返回的是
 * JSON 结构，因此使用 Jackson 直接将响应内容转换为本对象，不使用 XML DOM 或
 * XML 解析器。</p>
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZzjsHttpCasResponse {

    /**
     * CAS serviceResponse 业务节点。
     */
    private ZzjsHttpServiceResponse serviceResponse;
}
