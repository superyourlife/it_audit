package com.szkingdom.filemanager;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.Locale;

@RestController
public class FilePreviewController {

    private static final Logger log = LoggerFactory.getLogger(FilePreviewController.class);
    private static final int BUFFER_SIZE = 8192;

    /**
     * 预览文件。
     * 业务逻辑：复用文件模块已有分片下载能力获取文件流，并按老文件管理模块的 inline 响应方式输出给前端预览组件。
     */
    @GetMapping("/file/preview")
    public void previewPersonalFile(@RequestParam("fileCode") String fileCode,
                                    @RequestParam(value = "fileName", required = false) String fileName,
                                    @RequestParam(value = "fileType", required = false) String fileType,
                                    @RequestParam("fileSize") Long fileSize,
                                    HttpServletRequest request,
                                    HttpServletResponse response) throws Exception {
        FilePreviewRequest previewRequest = new FilePreviewRequest();
        previewRequest.setFileCode(fileCode);
        previewRequest.setFileName(fileName);
        previewRequest.setFileType(fileType);
        previewRequest.setFileSize(fileSize);
        doPreview(previewRequest, request, response);
    }

    private void doPreview(FilePreviewRequest previewRequest,
                           HttpServletRequest request,
                           HttpServletResponse response) throws Exception {
        if (previewRequest == null || StringUtils.isBlank(previewRequest.getFileCode())) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "fileCode is required");
            return;
        }
        if (previewRequest.getFileSize() == null || previewRequest.getFileSize() <= 0) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "fileSize is required");
            return;
        }

        String fileName = StringUtils.defaultIfBlank(previewRequest.getFileName(), "preview");
        String fileType = StringUtils.defaultIfBlank(previewRequest.getFileType(), resolveFileType(fileName));
        if (!isPreviewSupported(fileType)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "file preview is not supported");
            return;
        }
        String range = "bytes=0-" + (previewRequest.getFileSize() - 1);
        URI chunkDownloadUri = URI.create(resolveBaseUrl(request) + "/file/chunkDownload");
        log.info("文件预览流转发开始，fileCode={}, fileType={}, fileSize={}",
                previewRequest.getFileCode(), fileType, previewRequest.getFileSize());

        HttpURLConnection connection = (HttpURLConnection) chunkDownloadUri.toURL().openConnection();
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(60000);
        connection.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/json;charset=UTF-8");
        connection.setRequestProperty(HttpHeaders.ACCEPT, "application/octet-stream");
        connection.setRequestProperty(HttpHeaders.RANGE, range);
        connection.setRequestProperty("Content-range", range);
        copyRequestHeaders(request, connection);
        byte[] body = ("{\"fileCode\":\"" + escapeJson(previewRequest.getFileCode()) + "\"}")
                .getBytes(StandardCharsets.UTF_8);
        connection.setRequestProperty(HttpHeaders.CONTENT_LENGTH, String.valueOf(body.length));
        try (OutputStream outputStream = connection.getOutputStream()) {
            outputStream.write(body);
        }

        int status = connection.getResponseCode();
        if (status < HttpServletResponse.SC_OK || status >= HttpServletResponse.SC_MULTIPLE_CHOICES) {
            log.warn("文件预览流转发失败，fileCode={}, status={}", previewRequest.getFileCode(), status);
            response.sendError(status, "file preview failed");
            return;
        }

        response.reset();
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "*");
        response.setHeader(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "*");
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
        response.setHeader(HttpHeaders.PRAGMA, "no-cache");
        response.setDateHeader(HttpHeaders.EXPIRES, 0);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION,
                "inline; filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8.name()));
        response.setContentType(resolveContentType(fileType));

        try (InputStream inputStream = connection.getInputStream();
             ServletOutputStream outputStream = response.getOutputStream()) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int length;
            while ((length = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.flush();
        } finally {
            connection.disconnect();
        }
        log.info("文件预览流转发完成，fileCode={}", previewRequest.getFileCode());
    }

    private String resolveBaseUrl(HttpServletRequest request) {
        String contextPath = StringUtils.defaultString(request.getContextPath());
        return request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort() + contextPath;
    }

    private void copyRequestHeaders(HttpServletRequest request, HttpURLConnection connection) {
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames != null && headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            if (isSkipForwardHeader(headerName)) {
                continue;
            }
            Enumeration<String> values = request.getHeaders(headerName);
            while (values != null && values.hasMoreElements()) {
                String headerValue = values.nextElement();
                if (StringUtils.isNotBlank(headerValue)) {
                    connection.addRequestProperty(headerName, headerValue);
                }
            }
        }
    }

    private boolean isSkipForwardHeader(String headerName) {
        String name = StringUtils.defaultString(headerName).toLowerCase(Locale.ROOT);
        return HttpHeaders.HOST.toLowerCase(Locale.ROOT).equals(name)
                || HttpHeaders.CONTENT_LENGTH.toLowerCase(Locale.ROOT).equals(name)
                || HttpHeaders.CONTENT_TYPE.toLowerCase(Locale.ROOT).equals(name)
                || HttpHeaders.ACCEPT.toLowerCase(Locale.ROOT).equals(name)
                || HttpHeaders.RANGE.toLowerCase(Locale.ROOT).equals(name)
                || HttpHeaders.IF_NONE_MATCH.toLowerCase(Locale.ROOT).equals(name)
                || HttpHeaders.IF_MODIFIED_SINCE.toLowerCase(Locale.ROOT).equals(name)
                || "content-range".equals(name);
    }

    private String resolveFileType(String fileName) {
        int index = StringUtils.defaultString(fileName).lastIndexOf('.');
        return index >= 0 ? fileName.substring(index + 1) : "";
    }

    private boolean isPreviewSupported(String fileType) {
        String ext = StringUtils.defaultString(fileType).toLowerCase(Locale.ROOT);
        return "pdf".equals(ext)
                || Arrays.asList("png", "jpg", "jpeg", "gif", "bmp", "webp", "svg", "ico").contains(ext)
                || Arrays.asList("txt", "log", "md", "properties", "yaml", "yml", "csv", "json", "xml", "html", "htm").contains(ext)
                || Arrays.asList("doc", "docx", "xls", "xlsx").contains(ext);
    }

    private String resolveContentType(String fileType) {
        String ext = StringUtils.defaultString(fileType).toLowerCase(Locale.ROOT);
        if ("pdf".equals(ext)) {
            return "application/pdf";
        }
        if (Arrays.asList("png", "jpg", "jpeg", "gif", "bmp", "webp", "svg", "ico").contains(ext)) {
            return "image/" + ("jpg".equals(ext) ? "jpeg" : ext);
        }
        if (Arrays.asList("txt", "log", "md", "properties", "yaml", "yml", "csv").contains(ext)) {
            return "text/plain;charset=UTF-8";
        }
        if ("json".equals(ext)) {
            return "application/json;charset=UTF-8";
        }
        if ("xml".equals(ext)) {
            return "application/xml;charset=UTF-8";
        }
        if ("html".equals(ext) || "htm".equals(ext)) {
            return "text/html;charset=UTF-8";
        }
        if ("doc".equals(ext)) {
            return "application/msword";
        }
        if ("docx".equals(ext)) {
            return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        }
        if ("xls".equals(ext)) {
            return "application/vnd.ms-excel";
        }
        if ("xlsx".equals(ext)) {
            return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        }
        return "application/octet-stream";
    }

    private String escapeJson(String value) {
        return StringUtils.defaultString(value).replace("\\", "\\\\").replace("\"", "\\\"");
    }

    public static class FilePreviewRequest {
        private String fileCode;
        private String fileName;
        private String fileType;
        private Long fileSize;

        public String getFileCode() {
            return fileCode;
        }

        public void setFileCode(String fileCode) {
            this.fileCode = fileCode;
        }

        public String getFileName() {
            return fileName;
        }

        public void setFileName(String fileName) {
            this.fileName = fileName;
        }

        public String getFileType() {
            return fileType;
        }

        public void setFileType(String fileType) {
            this.fileType = fileType;
        }

        public Long getFileSize() {
            return fileSize;
        }

        public void setFileSize(Long fileSize) {
            this.fileSize = fileSize;
        }
    }
}
