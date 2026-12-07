package com.szkingdom.module.dataReport.transport;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Type;

@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
@RequiredArgsConstructor
public class FillBodyAdvice extends RequestBodyAdviceAdapter implements ResponseBodyAdvice<Object> {
    private static final String CONTEXT = FillBodyAdvice.class.getName();
    private final FillTransport transport;
    private final ObjectMapper json;
    private final HttpServletRequest request;

    private record Reply(byte[] key, String operation) {}

    @Override
    public boolean supports(MethodParameter parameter, Type type, Class<? extends HttpMessageConverter<?>> converter) {
        return parameter.hasMethodAnnotation(FillPayload.class) && transport.policy().enabled();
    }

    @Override
    public Object handleEmptyBody(Object body, HttpInputMessage message, MethodParameter parameter,
                                  Type type, Class<? extends HttpMessageConverter<?>> converter) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "填报请求缺少密文");
    }

    @Override
    public HttpInputMessage beforeBodyRead(HttpInputMessage message, MethodParameter parameter, Type type,
                                            Class<? extends HttpMessageConverter<?>> converter) {
        String operation = parameter.getMethod().getName();
        try {
            var envelope = json.readValue(message.getBody(), FillTransport.Envelope.class);
            var opened = transport.open(envelope, operation);
            request.setAttribute(CONTEXT, new Reply(opened.key(), operation));
            HttpHeaders headers = new HttpHeaders();
            headers.putAll(message.getHeaders());
            headers.setContentLength(opened.plaintext().length);
            return new HttpInputMessage() {
                public InputStream getBody() { return new ByteArrayInputStream(opened.plaintext()); }
                public HttpHeaders getHeaders() { return headers; }
            };
        } catch (Exception invalid) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "填报密文校验失败");
        }
    }

    @Override
    public boolean supports(MethodParameter method, Class<? extends HttpMessageConverter<?>> converter) {
        // 也覆盖由全局异常处理器生成的业务或参数校验响应。
        return request.getAttribute(CONTEXT) instanceof Reply;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter method, MediaType mediaType,
                                  Class<? extends HttpMessageConverter<?>> converter,
                                  ServerHttpRequest incoming, ServerHttpResponse outgoing) {
        Reply reply = (Reply) request.getAttribute(CONTEXT);
        try {
            outgoing.getHeaders().setCacheControl("no-store");
            return transport.seal(json.writeValueAsBytes(body), reply.key(), reply.operation());
        } catch (Exception failure) {
            throw new IllegalStateException("填报响应加密失败");
        }
    }
}
