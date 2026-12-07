package com.szkingdom.module.fileSync.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 文件传输客户端最终版
 * 所有路径查询操作全部使用POST+JSON，彻底解决415、405和路径乱码问题
 * 仅下载接口保留GET（使用Base64编码路径）
 */
@Slf4j
@Component
public class FileTransferClient {
    @Resource
    private  RestTemplate restTemplate;

    // 注入ObjectMapper用于JSON序列化
    @Resource
    private  ObjectMapper objectMapper;

    @Value("${file-sync.target-server-url}")
    private String targetServerUrl;



    @Value("${server.servlet.context-path}")
    private String contextPath;




    // ==========================================
    // 目标服务器操作（原有方法，完全兼容）
    // ==========================================

    public void createDirectoryIfNotExists(String dirPath) {
        createDirectoryIfNotExists(targetServerUrl, dirPath);
    }

    public boolean fileExists(String filePath) {
        return fileExists(targetServerUrl, filePath);
    }

    public long getLastModified(String filePath) {
        return getLastModified(targetServerUrl, filePath);
    }

    public String getFileMd5(String filePath) {
        return getFileMd5(targetServerUrl, filePath);
    }

    public long getFileSize(String filePath) {
        return getFileSize(targetServerUrl, filePath);
    }

    public Set<String> listAllFiles(String rootPath) {
        return listAllFiles(targetServerUrl, rootPath);
    }

    public void deleteFile(String filePath) {
        deleteFile(targetServerUrl, filePath);
    }

    public void createEmptyFile(String targetPath) {
        createEmptyFile(targetServerUrl, targetPath);
    }

    public boolean chunkExists(String fileId, int chunkNumber) {
        return chunkExists(targetServerUrl, fileId, chunkNumber);
    }

    // ==========================================
    // 通用服务器操作（全部POST+JSON，无任何GET）
    // ==========================================

    /**
     * 创建目录（任意服务器）
     */
    public void createDirectoryIfNotExists(String serverUrl, String dirPath) {
        Assert.hasText(serverUrl, "服务器地址不能为空");
        Assert.hasText(dirPath, "目录路径不能为空");

        try {
            String url = serverUrl + "/directory/create";
            Map<String, String> request = new HashMap<>();
            request.put("path", dirPath);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> requestEntity = new HttpEntity<>(objectMapper.writeValueAsString(request), headers);

            log.info("创建目录: {} -> {}", serverUrl, dirPath);
            restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
            log.info("目录创建成功: {}", dirPath);

        } catch (Exception e) {
            log.error("创建目录失败: {} -> {}", serverUrl, dirPath, e);
            throw new RuntimeException("创建目录失败: " + dirPath, e);
        }
    }

    /**
     * 检查文件是否存在（任意服务器）
     */
    public boolean fileExists(String serverUrl, String filePath) {
        Assert.hasText(serverUrl, "服务器地址不能为空");
        Assert.hasText(filePath, "文件路径不能为空");

        try {
            String url = serverUrl + "/exists";
            Map<String, String> request = new HashMap<>();
            request.put("path", filePath);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> requestEntity = new HttpEntity<>(objectMapper.writeValueAsString(request), headers);

            ResponseEntity<Boolean> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, Boolean.class);
            return Boolean.TRUE.equals(response.getBody());

        } catch (Exception e) {
            log.error("检查文件存在性失败: {} -> {}", serverUrl, filePath, e);
            return false;
        }
    }

    /**
     * 获取文件最后修改时间（任意服务器）
     */
    public long getLastModified(String serverUrl, String filePath) {
        Assert.hasText(serverUrl, "服务器地址不能为空");
        Assert.hasText(filePath, "文件路径不能为空");

        try {
            String url = serverUrl + "/last-modified";
            Map<String, String> request = new HashMap<>();
            request.put("path", filePath);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> requestEntity = new HttpEntity<>(objectMapper.writeValueAsString(request), headers);

            ResponseEntity<Long> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, Long.class);
            return response.getBody() != null ? response.getBody() : 0L;

        } catch (Exception e) {
            log.error("获取文件最后修改时间失败: {} -> {}", serverUrl, filePath, e);
            return 0L;
        }
    }

    /**
     * 获取文件MD5（任意服务器）
     */
    public String getFileMd5(String serverUrl, String filePath) {
        Assert.hasText(serverUrl, "服务器地址不能为空");
        Assert.hasText(filePath, "文件路径不能为空");

        try {
            String url = serverUrl + "/md5";
            Map<String, String> request = new HashMap<>();
            request.put("path", filePath);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> requestEntity = new HttpEntity<>(objectMapper.writeValueAsString(request), headers);

            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
            return response.getBody() != null ? response.getBody() : "";

        } catch (Exception e) {
            log.error("获取文件MD5失败: {} -> {}", serverUrl, filePath, e);
            return "";
        }
    }

    /**
     * 获取文件大小（任意服务器）
     */
    public long getFileSize(String serverUrl, String filePath) {
        Assert.hasText(serverUrl, "服务器地址不能为空");
        Assert.hasText(filePath, "文件路径不能为空");

        try {
            String url = serverUrl + "/size";
            Map<String, String> request = new HashMap<>();
            request.put("path", filePath);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> requestEntity = new HttpEntity<>(objectMapper.writeValueAsString(request), headers);

            ResponseEntity<Long> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, Long.class);
            return response.getBody() != null ? response.getBody() : -1L;

        } catch (Exception e) {
            log.error("获取文件大小失败: {} -> {}", serverUrl, filePath, e);
            return -1L;
        }
    }

    /**
     * 列出所有文件（任意服务器）
     */
    public Set<String> listAllFiles(String serverUrl, String rootPath) {
        Assert.hasText(serverUrl, "服务器地址不能为空");
        Assert.hasText(rootPath, "根目录路径不能为空");

        try {
            String url = serverUrl + "/directory/list-files";
            Map<String, String> request = new HashMap<>();
            request.put("root", rootPath);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> requestEntity = new HttpEntity<>(objectMapper.writeValueAsString(request), headers);

            ResponseEntity<Set> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, Set.class);
            return response.getBody();

        } catch (Exception e) {
            log.error("列出目录文件失败: {} -> {}", serverUrl, rootPath, e);
            return Set.of();
        }
    }

    /**
     * 删除文件（任意服务器）
     */
    public void deleteFile(String serverUrl, String filePath) {
        Assert.hasText(serverUrl, "服务器地址不能为空");
        Assert.hasText(filePath, "文件路径不能为空");

        try {
            String url = serverUrl + "/delete";
            Map<String, String> request = new HashMap<>();
            request.put("path", filePath);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> requestEntity = new HttpEntity<>(objectMapper.writeValueAsString(request), headers);

            log.info("删除文件: {} -> {}", serverUrl, filePath);
            restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
            log.info("文件删除成功: {}", filePath);

        } catch (Exception e) {
            log.error("删除文件失败: {} -> {}", serverUrl, filePath, e);
            throw new RuntimeException("删除文件失败: " + filePath, e);
        }
    }

    /**
     * 创建空文件（任意服务器）
     */
    public void createEmptyFile(String serverUrl, String targetPath) {
        Assert.hasText(serverUrl, "服务器地址不能为空");
        Assert.hasText(targetPath, "文件路径不能为空");

        try {
            String url = serverUrl + "/create-empty";
            Map<String, String> request = new HashMap<>();
            request.put("path", targetPath);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> requestEntity = new HttpEntity<>(objectMapper.writeValueAsString(request), headers);

            log.info("创建空文件: {} -> {}", serverUrl, targetPath);
            restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
            log.info("空文件创建成功: {}", targetPath);

        } catch (Exception e) {
            log.error("创建空文件失败: {} -> {}", serverUrl, targetPath, e);
            throw new RuntimeException("创建空文件失败: " + targetPath, e);
        }
    }

    /**
     * 检查分片是否存在（任意服务器）
     */
    public boolean chunkExists(String serverUrl, String fileId, int chunkNumber) {
        Assert.hasText(serverUrl, "服务器地址不能为空");
        Assert.hasText(fileId, "文件ID不能为空");
        Assert.isTrue(chunkNumber >= 0, "分片序号不能小于0");

        try {
            String url = serverUrl + "/chunk-exists";
            Map<String, Object> request = new HashMap<>();
            request.put("fileId", fileId);
            request.put("chunkNumber", chunkNumber);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> requestEntity = new HttpEntity<>(objectMapper.writeValueAsString(request), headers);

            ResponseEntity<Boolean> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, Boolean.class);
            return Boolean.TRUE.equals(response.getBody());

        } catch (Exception e) {
            log.error("检查分片存在性失败: fileId={}, chunk={}", fileId, chunkNumber, e);
            return false;
        }
    }

    // ==========================================
    // 远程文件下载专用方法
    // ==========================================

    public long getRemoteFileSize(String sourceServerUrl, String filePath) {
        return getFileSize(sourceServerUrl, filePath);
    }

    public long getRemoteLastModified(String sourceServerUrl, String filePath) {
        return getLastModified(sourceServerUrl, filePath);
    }

    public String getRemoteFileMd5(String sourceServerUrl, String filePath) {
        return getFileMd5(sourceServerUrl, filePath);
    }

    /**
     * 从源服务器下载文件分片（Base64编码路径）
     */
    public byte[] downloadChunk(String sourceServerUrl, String filePath, long offset, long chunkSize) {
        Assert.hasText(sourceServerUrl, "源服务器地址不能为空");
        Assert.hasText(filePath, "文件路径不能为空");
        Assert.isTrue(offset >= 0, "偏移量不能小于0");
        Assert.isTrue(chunkSize > 0, "分片大小必须大于0");

        try {
            // 使用URL安全的Base64编码路径
            String encodedPath = Base64.getUrlEncoder()
                    .encodeToString(filePath.getBytes(StandardCharsets.UTF_8));

            String url = sourceServerUrl + "/download?path=" + encodedPath;

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.RANGE, "bytes=" + offset + "-" + (offset + chunkSize - 1));
            HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

            ResponseEntity<byte[]> response = restTemplate.exchange(url, HttpMethod.GET, requestEntity, byte[].class);

            if (response.getStatusCode() != HttpStatus.PARTIAL_CONTENT && response.getStatusCode() != HttpStatus.OK) {
                throw new RuntimeException("下载分片失败: " + response.getStatusCode());
            }

            return response.getBody();

        } catch (Exception e) {
            log.error("下载分片失败: {} -> offset={}, size={}", filePath, offset, chunkSize, e);
            throw new RuntimeException("下载分片失败: " + filePath, e);
        }
    }

    // ==========================================
    // 目标服务器上传专用方法（本来就是POST+表单，无需修改）
    // ==========================================

    public void uploadFile(byte[] fileContent, String targetPath, String fileId) {
        Assert.notNull(fileContent, "文件内容不能为空");
        Assert.hasText(targetPath, "目标路径不能为空");
        Assert.hasText(fileId, "文件ID不能为空");

        try {
            String url = targetServerUrl + "/upload";

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new ByteArrayResource(fileContent) {
                @Override
                public @NotNull String getFilename() {
                    return new java.io.File(targetPath).getName();
                }
            });
            body.add("targetPath", targetPath);
            body.add("fileId", fileId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            log.info("上传小文件: fileId={}, targetPath={}", fileId, targetPath);
            restTemplate.postForObject(url, requestEntity, String.class);
            log.info("小文件上传成功: fileId={}", fileId);

        } catch (RestClientException e) {
            log.error("上传小文件失败: fileId={}, targetPath={}", fileId, targetPath, e);
            throw new RuntimeException("上传小文件失败: " + targetPath, e);
        }
    }

    public void uploadChunk(byte[] chunkData, String fileId, int chunkNumber,
                            int totalChunks, long chunkSize, long offset, String chunkMd5) {
        Assert.notNull(chunkData, "分片数据不能为空");
        Assert.hasText(fileId, "文件ID不能为空");
        Assert.isTrue(chunkNumber >= 0, "分片序号不能小于0");
        Assert.isTrue(totalChunks > 0, "总分片数必须大于0");
        Assert.isTrue(chunkSize > 0, "分片大小必须大于0");
        Assert.isTrue(offset >= 0, "偏移量不能小于0");
        Assert.hasText(chunkMd5, "分片MD5不能为空");

        try {
            String url = targetServerUrl + "/upload-chunk";

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("chunk", new ByteArrayResource(chunkData) {
                @Override
                public @NotNull String getFilename() {
                    return fileId + "_" + chunkNumber;
                }
            });
            body.add("fileId", fileId);
            body.add("chunkNumber", chunkNumber);
            body.add("totalChunks", totalChunks);
            body.add("chunkSize", chunkSize);
            body.add("offset", offset);
            body.add("chunkMd5", chunkMd5);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            log.info("上传分片: fileId={}, chunk={}/{}", fileId, chunkNumber, totalChunks);
            restTemplate.postForObject(url, requestEntity, String.class);
            log.info("分片上传成功: fileId={}, chunk={}/{}", fileId, chunkNumber, totalChunks);

        } catch (RestClientException e) {
            log.error("上传分片失败: fileId={}, chunk={}/{}", fileId, chunkNumber, totalChunks, e);
            throw new RuntimeException("上传分片失败: 文件ID=" + fileId + "，分片序号=" + chunkNumber, e);
        }
    }

    public boolean mergeChunks(String fileId, String targetPath, long fileSize, int totalChunks) {
        Assert.hasText(fileId, "文件ID不能为空");
        Assert.hasText(targetPath, "目标路径不能为空");
        Assert.isTrue(fileSize > 0, "文件大小必须大于0");
        Assert.isTrue(totalChunks > 0, "总分片数必须大于0");

        try {
            String url = targetServerUrl + "/merge-chunks";

            Map<String, Object> params = new HashMap<>();
            params.put("fileId", fileId);
            params.put("targetPath", targetPath);
            params.put("fileSize", fileSize);
            params.put("totalChunks", totalChunks);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> requestEntity = new HttpEntity<>(objectMapper.writeValueAsString(params), headers);

            log.info("合并分片: fileId={}, targetPath={}, totalChunks={}", fileId, targetPath, totalChunks);
            ResponseEntity<Boolean> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, Boolean.class);
            boolean mergeSuccess = Boolean.TRUE.equals(response.getBody());

            if (mergeSuccess) {
                log.info("分片合并成功: fileId={}", fileId);
            } else {
                log.warn("分片合并失败: fileId={}", fileId);
            }
            return mergeSuccess;

        } catch (Exception e) {
            log.error("分片合并异常: fileId={}, targetPath={}", fileId, targetPath, e);
            throw new RuntimeException("分片合并异常: 文件ID=" + fileId, e);
        }
    }
}