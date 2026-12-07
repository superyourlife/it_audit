package com.szkingdom.audit.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.util.IOUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.util.*;

@Slf4j
public class FileUtils {

    private static final String UPLOAD_PATH = "/baseFiles";
    private static final String LEGACY_FILE_PARENT_PATH = "/zxjt";
    private static final Set<String> ZXJT_ALLOWED_UPLOAD_FILE_TYPES = new HashSet<>(Arrays.asList(
            "doc", "docx", "xls", "xlsx", "ppt", "pptx", "pdf", "txt",
            "jpg", "jpeg", "bmp", "gif", "png", "ico", "swf", "eot", "svg"
    ));

    public static void downloadKnowledgeTemplate(HttpServletResponse response, String templateName) {
        downloadKnowledgeTemplate(response, templateName, null);
    }

    public static void downloadKnowledgeTemplate(HttpServletResponse response, String templateName, String fileName) {
        String filePath = "template/" + templateName;
        responseInit(response, templateName, fileName);
        ClassPathResource resource = new ClassPathResource(filePath);
        try (InputStream in = resource.getInputStream();
             OutputStream out = response.getOutputStream()) {
            toWrite(out, in);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }

    public static void downloadTempFile(HttpServletResponse response, Long id, String name, String fileParentPath) {
        String tempPath = getTempPath(id, ".xlsx", fileParentPath);
        responseInit(response, (name == null ? id : name) + ".xlsx");
        try (FileInputStream in = new FileInputStream(tempPath);
             OutputStream out = response.getOutputStream()) {
            toWrite(out, in);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }

    public static File saveTempFile(MultipartFile file, Boolean cleanFile) {
        return saveTempFile(file, "savetemp", cleanFile);
    }

    public static File saveTempFile(MultipartFile file) {
        return saveTempFile(file, false);
    }

    public static File saveTempFile(MultipartFile file, String parentPath, Boolean cleanFile) {
        String originalFilename = file.getOriginalFilename();
        String fileLastType = getFileLastType(originalFilename);

        Long id = System.currentTimeMillis();
        String tempPath = getTempPath(id, "." + fileLastType, parentPath);

        handleFilePath(tempPath);
        File resultFile = new File(tempPath);


        try (InputStream in = file.getInputStream();
             OutputStream out = new FileOutputStream(resultFile)) {
            toWrite(out, in);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        /*finally {
         *//*if(cleanFile){
                // TODO  清理或者删除MultipartFile file
            }*//*
            System.out.println("");
        }*/
        // 返回磁盘上已经生成好的本地文件对象
        return resultFile;
    }

    public static void deleteTempFile(Long id, String fileParentPath) {
        String tempPath = FileUtils.getTempPath(id, ".xlsx", fileParentPath);
        File file = new File(tempPath);
        file.delete();
    }

    public static void deleteTempFile(Long id) {
        deleteTempFile(id, null);
    }

    public static void toWrite(OutputStream out, InputStream in) throws IOException {
        byte[] b = new byte[200];
        int len;
        while ((len = in.read(b)) > 0) {
            out.write(b, 0, len);
        }
        out.flush();
    }

    public static void responseInit(HttpServletResponse response, String templateName) {
        responseInit(response, templateName, null);
    }


    public static void responseInit(HttpServletResponse response, String templateName, String fileName) {
        response.reset();
        // 设置response
        response.setContentType("application/octet-stream");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Expose-Headers", "*");
        // 设置文件名(中文会乱码)
        if (StringUtils.isEmpty(fileName)) {
            fileName = templateName;
        }
        String encode = null;
        try {
            encode = URLEncoder.encode(fileName, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        response.setHeader("Content-Disposition", "attachment;filename=" + encode);
        response.setHeader("Pragma", "no-cache");

    }

    public static String getTempPath(Long currentTimeMillis, String fileType, String fileParentPath) {
        if (fileParentPath == null) {
            fileParentPath = "temp";
        }
        String property = System.getProperty("user.dir");
        String outFilePath = property + "/" + fileParentPath + "/" + currentTimeMillis + fileType;
        return outFilePath;
    }

    public static void handleFilePath(String path) {
        int index = path.lastIndexOf("/");
        String parent = path.substring(0, index);
        File pFile = new File(parent);
        if (!pFile.exists()) {
            pFile.mkdirs();
        }
    }

    public static String getFileLastType(String originalFilename) {
        if (originalFilename != null && originalFilename.length() > 0) {
            int lastIndexOfDot = originalFilename.lastIndexOf('.');
            if (lastIndexOfDot > 0 && lastIndexOfDot < originalFilename.length() - 1) {
                return originalFilename.substring(lastIndexOfDot + 1);
            }
        }
        return "";
    }

    /**
     * 单文件上传
     * 返回一个Map集合，目标是业务需要存储一些文件信息
     * 其中包含两个元素
     * key:fileName
     * value:原始文件名称
     * key:filePath(相对路径)
     * value:文件路径(真实文件名称)
     */
    public static Map<String, String> uploadFile(MultipartFile file, String fileId, String parentPath, String oldFilePath, String tenantId) {
        //0、如果存在旧文件
        if (oldFilePath != null) {
            File oldFile = new File(getBaseFilePath() + parentPath + oldFilePath);
            if (oldFile.exists()) {
                oldFile.delete();
            }
        }
        //1、读取文件名称
        String fileName = file.getOriginalFilename();
        // 获取当前日期作为文件夹名（格式：yyyy-MM-dd）
        String dateFolder = DateUtil.format(new Date(), "yyyy/MM/dd");
        //2、文件名称解析 按照.进行拆解
        if (fileName == null) {
            throw new RuntimeException("文件名称为空");
        }
        String fileSize = String.valueOf(file.getSize());
        String[] split = fileName.split("\\.");
        //3、第一个拆解出来的是真实文件名称，最后一个拆解出来的是类型
        String fileType = split[split.length - 1];
        //4、重命名名称 防止文件名脚本注入
        String newFileName = split[0];
        // 文件存储的相对目录路径
        String relativeFileFolder;

        if (tenantId == null) {
            relativeFileFolder = parentPath + "/" + dateFolder + "/";
        } else {
            relativeFileFolder = "/tenantId/" + tenantId + parentPath + "/" + dateFolder + "/";
        }

        String filePath = relativeFileFolder + fileId + "." + fileType;
        //判断文件夹是否存在
        if (!FileUtil.isDirectory(getBaseFilePath() + relativeFileFolder)) {
            FileUtil.mkdir(getBaseFilePath() + relativeFileFolder);
        }
        //5、文件路径和实际存储名称
        File dest = new File(getBaseFilePath() + filePath);
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败：" + e);
        }
        Map<String, String> map = new HashMap<>();
        map.put("fileName", newFileName);
        map.put("filePath", filePath);
        map.put("fileType", fileType);
        map.put("fileSize", fileSize);
        map.put("fileId", fileId);
        return map;
    }

    /**
     * 中信建投项目文件上传。
     * 规则与等保管理附件上传保持一致：文件名取第一个点号前的内容，文件类型取最后一个点号后的内容。
     * 示例：监测方案列表.txt.xlsx -> fileName=监测方案列表, fileType=xlsx, displayFileName=监测方案列表.xlsx。
     */
    public static Map<String, String> uploadZxjtFile(MultipartFile file, String fileId, String parentPath, String oldFilePath, String tenantId) {
        validateZxjtUploadFileType(file);
        Map<String, String> fileInfo = uploadFile(file, fileId, parentPath, oldFilePath, tenantId);
        fileInfo.put("displayFileName", buildZxjtUploadDisplayFileName(fileInfo));
        return fileInfo;
    }

    /**
     * 校验中信建投项目上传文件类型。
     */
    public static void validateZxjtUploadFileType(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }
        validateZxjtUploadFileType(file.getOriginalFilename());
    }

    /**
     * 校验中信建投项目上传文件类型。
     */
    public static void validateZxjtUploadFileType(String originalFilename) {
        String fileType = getFileLastType(originalFilename);
        if (StringUtils.isBlank(fileType) || !ZXJT_ALLOWED_UPLOAD_FILE_TYPES.contains(fileType.toLowerCase(Locale.ROOT))) {
            throw new RuntimeException("不支持的文件类型，仅支持上传doc、docx、xls、xlsx、ppt、pptx、pdf、txt、jpg、jpeg、bmp、gif、png、ico、swf、eot、svg文件");
        }
    }

    /**
     * 按中信建投项目上传规则生成展示文件名。
     */
    public static String buildZxjtUploadDisplayFileName(Map<String, String> fileInfo) {
        if (fileInfo == null) {
            return "";
        }
        String fileName = fileInfo.get("fileName");
        String fileType = fileInfo.get("fileType");
        if (StringUtils.isBlank(fileType)) {
            return fileName;
        }
        return fileName + "." + fileType;
    }

    /**
     * 按中信建投项目上传规则生成展示文件名。
     * 适用于已有自定义存储逻辑、只需要复用文件名规则的业务。
     */
    public static String buildZxjtUploadDisplayFileName(String originalFilename) {
        if (StringUtils.isBlank(originalFilename)) {
            return "";
        }
        String[] split = originalFilename.split("\\.");
        String fileName = split[0];
        String fileType = split.length > 1 ? split[split.length - 1] : "";
        if (StringUtils.isBlank(fileType)) {
            return fileName;
        }
        return fileName + "." + fileType;
    }

    /**
     * 文件下载/文件预览
     */
    public static void downloadFile(HttpServletResponse response, String filePath,
                                    String fileName,
                                    String fileType,
                                    Boolean isPreview) throws IOException {
        //1、根据存储路径获取文件
        File file = new File(getBaseFilePath() + filePath);
        //2、如果文件不存在直接返回
        if (!file.exists()) {
            throw new RuntimeException("文件不存在");
        }
        String headerFileName = StringUtils.isBlank(fileType) ? fileName : fileName + "." + fileType;
        //3、设置响应头和响应内容类型
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, (isPreview ? "inline" : "attachment") + "; filename=" + URLEncoder.encode(headerFileName, "UTF-8"));
        String contentType = null;
        if (isPreview) {
            // 手动指定最常见的预览类型
            if (headerFileName.endsWith(".pdf")) {
                contentType = MediaType.APPLICATION_PDF_VALUE;
            } else if (headerFileName.endsWith(".png")) {
                contentType = "image/png";
            } else if (headerFileName.endsWith(".jpg") || headerFileName.endsWith(".jpeg")) {
                contentType = "image/jpeg";
            } else if (headerFileName.endsWith(".xlsx")) {
                contentType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            } else if (headerFileName.endsWith(".xls")) {
                contentType = "application/vnd.ms-excel";
            } else if(headerFileName.endsWith(".doc")){
                contentType = "application/msword";
            }else if(headerFileName.endsWith(".docx")){
                contentType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            }else {
                contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }
        }
        response.setContentType(contentType);

        //4、读取文件流
        FileInputStream fileInputStream = new FileInputStream(file);
        //5、 将文件内容写入响应输出流
        IOUtils.copy(fileInputStream, response.getOutputStream());
        response.flushBuffer();
        //6、关闭输入流
        fileInputStream.close();
    }

    //生成一个空txt并下载
    public static void downloadEmptyTxt(HttpServletResponse response) {
        OutputStream out = null;
        try {
            // 设置响应头
            responseInit(response, "参数有误，该法规可能不存在，请检查" + ".txt");

            // 直接写入空内容
            out = response.getOutputStream();
            out.flush();

        } catch (Exception e) {
            log.error("下载空txt文件失败: {}", e.getMessage());
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                    log.error("关闭输出流失败: {}", e.getMessage());
                }
            }
        }
    }

    /**
     * 文件删除
     */
    public static boolean deleteFile(String filePath) {
        File file = new File(getBaseFilePath() + filePath);
        if (file.exists()) {
            return file.delete();
        }
        return true;
    }

    /**
     * 解析可读取的文件相对路径。先按传入路径查找，找不到时再到/zxjt目录下查找。
     */
    public static String resolveReadableFilePath(String filePath) {
        if (StringUtils.isBlank(filePath)) {
            return filePath;
        }
        String actualFilePath = normalizeBaseRelativeFilePath(filePath);
        if (existsInBaseFilePath(actualFilePath)) {
            return actualFilePath;
        }
        String legacyFilePath = toLegacyFilePath(actualFilePath);
        if (StringUtils.isNotBlank(legacyFilePath) && existsInBaseFilePath(legacyFilePath)) {
            return legacyFilePath;
        }
        return actualFilePath;
    }

    /**
     * 解析可读取的文件。先按传入路径查找，找不到时再到/zxjt目录下查找。
     */
    public static File resolveReadableFile(String filePath) {
        String readableFilePath = resolveReadableFilePath(filePath);
        return StringUtils.isBlank(readableFilePath) ? null : new File(getBaseFilePath() + readableFilePath);
    }

    private static boolean existsInBaseFilePath(String filePath) {
        return new File(getBaseFilePath() + filePath).exists();
    }

    private static String normalizeBaseRelativeFilePath(String filePath) {
        String actualPath = StringUtils.trimToEmpty(filePath).replace("\\", "/");
        return actualPath.startsWith("/") ? actualPath : "/" + actualPath;
    }

    private static String toLegacyFilePath(String filePath) {
        String relativePath = normalizeBaseRelativeFilePath(filePath);
        while (relativePath.startsWith("/")) {
            relativePath = relativePath.substring(1);
        }
        if (StringUtils.isBlank(relativePath)) {
            return relativePath;
        }
        if (relativePath.equals("zxjt") || relativePath.startsWith("zxjt/")) {
            return "/" + relativePath;
        }
        return LEGACY_FILE_PARENT_PATH + "/" + relativePath;
    }

    /**
     * 批量文件上传
     */
    public static List<Map<String, String>> uploadFiles(MultipartFile[] files, List<String> fileIds, String parentPath, String tenantId) {
        List<Map<String, String>> results = new ArrayList<>();
        if (fileIds == null || fileIds.isEmpty()) {
            return results;
        }
        //随即分配🆔给待上传的文件
        for (int i = fileIds.size() - 1; i >= 0; i--) {
            Map<String, String> map = uploadFile(files[i], fileIds.get(i), parentPath, null, tenantId);
            results.add(map);
        }
        return results;

    }

    /**
     * 获取文件存储根路径
     */
    public static String getBaseFilePath() {
        // 1) 优先从 -Dupload.path=xxx 读取
        String systemPropertyPath = System.getProperty("upload.path");
        if (systemPropertyPath != null && !systemPropertyPath.isEmpty()) {
            return System.getProperty("user.dir") + systemPropertyPath;
        }
        return System.getProperty("user.dir") + UPLOAD_PATH;
    }
}
