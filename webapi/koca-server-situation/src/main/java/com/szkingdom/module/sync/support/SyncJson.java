package com.szkingdom.module.sync.support;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

/**
 * 同步接口自己的 JSON 序列化，不用应用全局的 ObjectMapper，避免框架的定制（日期格式、脱敏等）改变报文。
 * 报文里的值统一是字符串，见 {@link com.szkingdom.module.sync.jdbc.ValueCodec}。
 */
public final class SyncJson {

    public static final ObjectMapper MAPPER = new ObjectMapper()
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private static final TypeReference<List<String>> STRING_LIST = new TypeReference<>() {
    };

    private SyncJson() {
    }

    public static byte[] write(Object value) {
        try {
            return MAPPER.writeValueAsBytes(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("同步报文序列化失败", e);
        }
    }

    public static String writeString(Object value) {
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("同步报文序列化失败", e);
        }
    }

    public static <T> T read(byte[] body, Class<T> type) {
        try {
            return MAPPER.readValue(body, type);
        } catch (IOException e) {
            throw new UncheckedIOException("同步报文解析失败：" + e.getMessage(), e);
        }
    }

    public static <T> T read(String body, TypeReference<T> type) {
        try {
            return MAPPER.readValue(body, type);
        } catch (IOException e) {
            throw new UncheckedIOException("同步报文解析失败：" + e.getMessage(), e);
        }
    }

    public static List<String> readStringList(String json) {
        return read(json, STRING_LIST);
    }
}
