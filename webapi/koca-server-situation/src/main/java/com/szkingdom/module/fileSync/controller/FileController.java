package com.szkingdom.module.fileSync.controller;

import com.szkingdom.module.fileSync.service.TargetFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Base64;
import java.util.Map;
import java.util.Set;

/**
 * 文件服务控制器
 * 所有路径查询接口使用POST避免URL编码乱码问题
 */
@Slf4j
@RestController
@RequestMapping("/api/file")
@Tag(name = "目标服务器文件接口", description = "跨服务器文件同步的核心操作接口")
public class FileController {

    @Autowired
    private TargetFileService targetFileService;

    // ==========================================
    // 路径查询类接口（全部改为POST，彻底解决乱码）
    // ==========================================

    @PostMapping("/exists")
    @Operation(summary = "检查文件是否存在", description = "检查指定路径的文件或目录是否存在")
    public ResponseEntity<Boolean> fileExists(@RequestBody Map<String, String> request) {
        try {
            String path = request.get("path");
            boolean exists = targetFileService.fileExists(path);
            return ResponseEntity.ok(exists);
        } catch (Exception e) {
            log.error("检查文件存在性失败: path={}", request.get("path"), e);
            return ResponseEntity.ok(false);
        }
    }

    @PostMapping("/size")
    @Operation(summary = "获取文件大小", description = "获取指定文件的字节大小")
    public ResponseEntity<Long> getFileSize(@RequestBody Map<String, String> request) {
        try {
            String path = request.get("path");
            long size = targetFileService.getFileSize(path);
            return ResponseEntity.ok(size);
        } catch (Exception e) {
            log.error("获取文件大小失败: path={}", request.get("path"), e);
            return ResponseEntity.ok(-1L);
        }
    }

    @PostMapping("/last-modified")
    @Operation(summary = "获取文件最后修改时间", description = "返回时间戳（毫秒）")
    public ResponseEntity<Long> getLastModified(@RequestBody Map<String, String> request) {
        try {
            String path = request.get("path");
            long time = targetFileService.getLastModified(path);
            return ResponseEntity.ok(time);
        } catch (Exception e) {
            log.error("获取文件最后修改时间失败: path={}", request.get("path"), e);
            return ResponseEntity.ok(0L);
        }
    }

    @PostMapping("/md5")
    @Operation(summary = "获取文件MD5", description = "计算指定文件的MD5哈希值")
    public ResponseEntity<String> getFileMd5(@RequestBody Map<String, String> request) {
        try {
            String path = request.get("path");
            String md5 = targetFileService.getFileMd5(path);
            return ResponseEntity.ok(md5);
        } catch (Exception e) {
            log.error("获取文件MD5失败: path={}", request.get("path"), e);
            return ResponseEntity.ok("");
        }
    }

    @PostMapping("/chunk-exists")
    @Operation(summary = "检查分片是否存在", description = "检查指定文件的指定分片是否已上传")
    public ResponseEntity<Boolean> chunkExists(@RequestBody Map<String, Object> request) {
        try {
            String fileId = (String) request.get("fileId");
            int chunkNumber = (Integer) request.get("chunkNumber");
            boolean exists = targetFileService.chunkExists(fileId, chunkNumber);
            return ResponseEntity.ok(exists);
        } catch (Exception e) {
            log.error("检查分片存在性失败: fileId={}, chunk={}", request.get("fileId"), request.get("chunkNumber"), e);
            return ResponseEntity.ok(false);
        }
    }

    @PostMapping("/directory/list-files")
    @Operation(summary = "递归列出目录下所有文件", description = "返回所有文件的相对路径集合")
    public ResponseEntity<Set<String>> listAllFiles(@RequestBody Map<String, String> request) {
        try {
            String root = request.get("root");
            Set<String> files = targetFileService.listAllFiles(root);
            return ResponseEntity.ok(files);
        } catch (Exception e) {
            log.error("列出目录文件失败: root={}", request.get("root"), e);
            return ResponseEntity.ok(Set.of());
        }
    }

    @PostMapping("/directory/create")
    @Operation(summary = "创建目录", description = "递归创建所有不存在的父目录")
    public ResponseEntity<String> createDirectory(@RequestBody Map<String, String> request) {
        try {
            String path = request.get("path");
            targetFileService.createDirectoryIfNotExists(path);
            return ResponseEntity.ok("success");
        } catch (Exception e) {
            log.error("创建目录失败: path={}", request.get("path"), e);
            return ResponseEntity.ok("error");
        }
    }

    @PostMapping("/delete")
    @Operation(summary = "删除文件或目录", description = "删除指定路径的文件或空目录")
    public ResponseEntity<String> deleteFile(@RequestBody Map<String, String> request) {
        try {
            String path = request.get("path");
            targetFileService.deleteFile(path);
            return ResponseEntity.ok("success");
        } catch (Exception e) {
            log.error("删除文件失败: path={}", request.get("path"), e);
            return ResponseEntity.ok("error");
        }
    }

    @PostMapping("/create-empty")
    @Operation(summary = "创建空文件", description = "创建指定路径的空文件")
    public ResponseEntity<String> createEmptyFile(@RequestBody Map<String, String> request) {
        try {
            String path = request.get("path");
            targetFileService.createEmptyFile(path);
            return ResponseEntity.ok("success");
        } catch (Exception e) {
            log.error("创建空文件失败: path={}", request.get("path"), e);
            return ResponseEntity.ok("error");
        }
    }

    // ==========================================
    // 文件上传与合并接口（保持不变，本来就是POST）
    // ==========================================

    @PostMapping("/upload")
    @Operation(summary = "小文件直接上传", description = "适用于小于20MB的文件")
    public ResponseEntity<String> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("targetPath") String targetPath,
            @RequestParam("fileId") String fileId) {
        try {
            targetFileService.saveFile(file, targetPath, fileId);
            return ResponseEntity.ok("success");
        } catch (Exception e) {
            log.error("文件上传失败: targetPath={}", targetPath, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PostMapping("/upload-chunk")
    @Operation(summary = "上传文件分片", description = "适用于大于20MB的大文件")
    public ResponseEntity<String> uploadChunk(
            @RequestParam("chunk") MultipartFile chunk,
            @RequestParam("fileId") String fileId,
            @RequestParam("chunkNumber") int chunkNumber,
            @RequestParam("totalChunks") int totalChunks,
            @RequestParam("chunkSize") long chunkSize,
            @RequestParam("offset") long offset,
            @RequestParam("chunkMd5") String chunkMd5) {
        try {
            targetFileService.saveChunk(chunk, fileId, chunkNumber, chunkMd5);
            return ResponseEntity.ok("success");
        } catch (Exception e) {
            log.error("分片上传失败: fileId={}, chunk={}", fileId, chunkNumber, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PostMapping("/merge-chunks")
    @Operation(summary = "合并文件分片", description = "所有分片上传完成后调用此接口合并")
    public ResponseEntity<Boolean> mergeChunks(@RequestBody Map<String, Object> request) {
        try {
            String fileId = (String) request.get("fileId");
            String targetPath = (String) request.get("targetPath");
            long fileSize = Long.parseLong(request.get("fileSize").toString());
            int totalChunks = (Integer) request.get("totalChunks");

            boolean success = targetFileService.mergeChunks(fileId, targetPath, fileSize, totalChunks);
            return ResponseEntity.ok(success);
        } catch (Exception e) {
            log.error("文件合并失败: fileId={}", request.get("fileId"), e);
            return ResponseEntity.ok(false);
        }
    }

    // ==========================================
    // 文件下载接口（保留GET，使用Base64编码路径避免乱码）
    // ==========================================

    @GetMapping("/download")
    @Operation(summary = "下载文件", description = "支持HTTP Range断点续传，路径使用Base64 URL安全编码")
    public ResponseEntity<byte[]> downloadFile(
            @RequestParam @Parameter(description = "Base64 URL安全编码的文件绝对路径", required = true) String path,
            @RequestHeader(value = HttpHeaders.RANGE, required = false) String rangeHeader) throws IOException {

        // 解码Base64路径（使用URL安全解码器）
        String decodedPath = new String(
                Base64.getUrlDecoder().decode(path),
                StandardCharsets.UTF_8
        );

        File file = new File(decodedPath);
        if (!file.exists() || !file.isFile()) {
            log.error("文件不存在: {}", decodedPath);
            return ResponseEntity.notFound().build();
        }

        long fileLength = file.length();
        HttpHeaders headers = new HttpHeaders();

        // ==========================================
        // Tomcat 10.1.49+ 最终解决方案
        // 完全移除filename字段，只保留RFC 5987标准的filename*
        // 所有现代浏览器（Chrome/Firefox/Edge/Safari 11+）都完美支持
        // ==========================================
        String fileName = file.getName();
        // 严格按照RFC 5987编码：UTF-8编码 + 空格替换为%20
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                .replace("+", "%20")
                .replace("*", "%2A")
                .replace("%7E", "~"); // RFC 5987要求~不编码

        // 只设置filename*，不设置filename，彻底避免中文字符
        headers.add(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename*=UTF-8''" + encodedFileName);

        // 处理Content-Type，设置默认值避免null
        String contentType = Files.probeContentType(file.toPath());
        if (contentType == null) {
            contentType = "application/octet-stream";
        }
        headers.add(HttpHeaders.CONTENT_TYPE, contentType);

        // 处理Range断点续传请求
        if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
            String[] ranges = rangeHeader.substring(6).split("-");
            long start = Long.parseLong(ranges[0]);
            long end = ranges.length > 1 && !ranges[1].isEmpty() ? Long.parseLong(ranges[1]) : fileLength - 1;

            if (start >= fileLength || end >= fileLength) {
                return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE).build();
            }

            long contentLength = end - start + 1;
            headers.add(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + fileLength);
            headers.add(HttpHeaders.CONTENT_LENGTH, String.valueOf(contentLength));

            byte[] buffer = new byte[(int) contentLength];
            try (InputStream is = new FileInputStream(file)) {
                is.skip(start);
                is.read(buffer);
            }

            return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                    .headers(headers)
                    .body(buffer);
        }

        // 完整文件下载
        byte[] content = Files.readAllBytes(file.toPath());
        headers.add(HttpHeaders.CONTENT_LENGTH, String.valueOf(fileLength));
        return ResponseEntity.ok()
                .headers(headers)
                .body(content);
    }
}