package com.szkingdom.audit.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.zip.ParallelScatterZipCreator;
import org.apache.commons.compress.archivers.zip.UnixStat;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.apache.commons.compress.parallel.InputStreamSupplier;
import org.apache.commons.io.input.NullInputStream;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.RedisTemplate;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * @Classname: ZipUtills
 * @Description: 文件打包工具类
 * @Date: 12/13/24 2:25 PM
 * @Created by LiGuangqiao
 */
@Slf4j
public class ZipUtils {

    private static final ThreadFactory factory = new ThreadFactoryBuilder().setNameFormat("compressFileList - pool -").build();
    private static final ExecutorService executor = new ThreadPoolExecutor(5, 10, 60, TimeUnit.SECONDS, new LinkedBlockingQueue<>(20), factory);

    /**
     * Map<File,String> key:文件 、value:文件名
     */
    public static String ZipFiles(String parentPath, Map<File, String> filesInfoMap, ZipListener listener, String fileId) throws Exception {
        String zipName = StringUtils.isEmpty(fileId) ? System.currentTimeMillis() + ".zip" : fileId + ".zip";
        int total = filesInfoMap.size();
        AtomicInteger count = new AtomicInteger(0);
        String dateFolder = DateUtil.format(new Date(), "yyyy/MM/dd");
        String basePath = parentPath + "/" + dateFolder + "/";
        //判断文件夹是否存在
        if (!FileUtil.isDirectory(FileUtils.getBaseFilePath() + basePath)) {
            FileUtil.mkdir(FileUtils.getBaseFilePath() + basePath);
        }
        String outputPath = basePath + zipName;
        try (FileOutputStream fos = new FileOutputStream(FileUtils.getBaseFilePath() + outputPath);
             ZipOutputStream zipOut = new ZipOutputStream(fos)) {
            if (total == 0) {
                if (listener != null) {
                    count.set(100);
                    listener.onProcess(zipName, count.intValue(), 100);
                }
                //读取默认的文件
                String filePath = "template/default.txt";
                ClassPathResource resource = new ClassPathResource(filePath);
                try (InputStream fis = resource.getInputStream()) {
                    ZipEntry zipEntry = new ZipEntry("当前没有关联的证据文件.txt");
                    zipOut.putNextEntry(zipEntry);
                    // 写入文件数据
                    byte[] buffer = new byte[4096];
                    int length;
                    while ((length = fis.read(buffer)) >= 0) {
                        zipOut.write(buffer, 0, length);
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            filesInfoMap.forEach((file, fileName) -> {
                if (listener != null) {
                    count.incrementAndGet();
                    listener.onProcess(zipName, count.intValue(), total);
                }
                // 添加文件到 ZIP
                if (file.exists()) {
                    try (FileInputStream fis = new FileInputStream(file)) {
                        handleSingleFile(zipOut, fis, fileName);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                } else {
                    log.info(file.getName() + "在服务器上不存在");
                }
            });
        }
        return outputPath;
    }

    /**
     * 文件打包方法
     */
    static void handleSingleFile(ZipOutputStream zipOut, FileInputStream fis, String fileName) throws IOException {
        ZipEntry zipEntry = new ZipEntry(fileName);
        zipOut.putNextEntry(zipEntry);
        // 写入文件数据
        byte[] buffer = new byte[4096];
        int length;
        while ((length = fis.read(buffer)) >= 0) {
            zipOut.write(buffer, 0, length);
        }

    }

    /**
     * 公共的生成文件的功能
     *
     * @param filePaths
     * @param aliasFileList
     * @param zipFilePath
     * @param zipFileName
     * @throws IOException
     */
    public static String zipFiles(List<String> filePaths, List<String> aliasFileList, String zipFilePath, String zipFileName, String redisKey, RedisTemplate<Object, Object> redisTemplate,Integer start) throws IOException {

        // 检查输入参数
        if (filePaths.size() != aliasFileList.size()) {
            throw new IllegalArgumentException("文件路径列表和别名列表长度不一致");
        }

        // 创建输出目录（如果不存在）
        Path outputDir = Paths.get(zipFilePath);
        if (!Files.exists(outputDir)) {
            Files.createDirectories(outputDir);
        }

        // 创建ZIP文件路径
        Path zipPath = outputDir.resolve(zipFileName + ".zip");
        int part =   (100 - start) / 100;
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipPath.toFile()))) {
            int size = filePaths.size();
            for (int i = 0; i < size; i++) {
                String aliasPath = aliasFileList.get(i);
                // 确保aliasPath使用正斜杠
                aliasPath = aliasPath.replace('\\', '/');
                String sourcePath = filePaths.get(i);
                // 添加ZIP条目
                zos.putNextEntry(new ZipEntry(aliasPath));
                if (StringUtils.isEmpty(sourcePath)) {
                    // 如果sourceFile是空的，则添加一个空文件
                    if (StringUtils.isEmpty(aliasPath)) {
                        zos.write(new byte[0]);
                    }
                } else {
                    Path sourceFile = Paths.get(sourcePath);
                    // 写入文件内容
                    try {
                        Files.copy(sourceFile, zos);
                    } catch (IOException e) {
                        log.error("文件找不到，写入空数据：{}", sourcePath, e);
                        zos.write(new byte[0]);
                    }
                }
                zos.closeEntry();
                // 通过redis 记录执行百分比
                if (redisTemplate != null&& StringUtils.isNotBlank(redisKey)) {
                    // 睡1秒
                    /*try {
                        Thread.sleep(2000);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }*/
                    redisTemplate.opsForValue().set(redisKey,   ((i*(100-start))/size+start)+"%");
                }

            }
        }
        return zipFileName + ".zip";
    }

    public static void compressFileList(String zipOutName, List<String> fileNameList){
        ParallelScatterZipCreator parallelScatterZipCreator = new ParallelScatterZipCreator(executor);
        try (   OutputStream outputStream = new FileOutputStream(zipOutName);
                ZipArchiveOutputStream zipArchiveOutputStream
                        = new ZipArchiveOutputStream(outputStream); ) {
            zipArchiveOutputStream.setEncoding("UTF-8");
            for (String fileName : fileNameList) {
                File inFile = new File(fileName);
                final InputStreamSupplier inputStreamSupplier = () -> {
                    try {
                        return new FileInputStream(inFile);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                        return new NullInputStream(0);
                    }
                };
                ZipArchiveEntry zipArchiveEntry = new ZipArchiveEntry(inFile.getName());
                zipArchiveEntry.setMethod(ZipArchiveEntry.DEFLATED);
                zipArchiveEntry.setSize(inFile.length());
                zipArchiveEntry.setUnixMode(UnixStat.FILE_FLAG | 436);
                parallelScatterZipCreator.addArchiveEntry(zipArchiveEntry, inputStreamSupplier);
            }
            parallelScatterZipCreator.writeTo(zipArchiveOutputStream);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }


    }

    /**
     * 公共的生成文件的功能
     *
     * @param filePaths
     * @param aliasFileList
     * @param zipFilePath
     * @param zipFileName
     * @throws IOException
     */
    public static String zipFiles1(List<String> filePaths, List<String> aliasFileList, String zipFilePath, String zipFileName) throws IOException {
        if (filePaths.size() != aliasFileList.size()) {
            throw new IllegalArgumentException("文件路径列表和别名列表长度不一致");
        }

        // 创建输出目录
        Path outputDir = Paths.get(zipFilePath);
        if (!Files.exists(outputDir)) {
            Files.createDirectories(outputDir);
        }

        // 构造 ZIP 文件路径
        Path zipPath = outputDir.resolve(zipFileName + ".zip");

        Set<String> entryNames = new HashSet<>();

        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipPath.toFile()))) {
            for (int i = 0; i < filePaths.size(); i++) {
                String originalAlias = aliasFileList.get(i).replace('\\', '/');
                String aliasPath = originalAlias;
                String sourcePath = filePaths.get(i);

                // 避免重复 ZipEntry 名称
                int counter = 1;
                while (entryNames.contains(aliasPath)) {
                    int dotIndex = originalAlias.lastIndexOf('.');
                    if (dotIndex > 0) {
                        aliasPath = originalAlias.substring(0, dotIndex) + "_" + counter + originalAlias.substring(dotIndex);
                    } else {
                        aliasPath = originalAlias + "_" + counter;
                    }
                    counter++;
                }
                entryNames.add(aliasPath);

                zos.putNextEntry(new ZipEntry(aliasPath));

                if (StringUtils.isEmpty(sourcePath) || !Files.exists(Paths.get(sourcePath))) {
                    log.warn("文件不存在或路径为空：{}，写入空文件", sourcePath);
                    zos.write(new byte[0]);
                } else {
                    log.info("添加文件到压缩包: {} -> {}", sourcePath, aliasPath);
                    Files.copy(Paths.get(sourcePath), zos);
                }

                zos.closeEntry();
            }
        }

        return zipPath.toAbsolutePath().toString();
    }

//    public static String zipFiles1(List<String> filePaths, List<String> aliasFileList, String zipFilePath, String zipFileName) throws IOException {
//        if (filePaths.size() != aliasFileList.size()) {
//            throw new IllegalArgumentException("文件路径列表和别名列表长度不一致");
//        }
//
//        // 创建输出目录
//        Path outputDir = Paths.get(zipFilePath);
//        if (!Files.exists(outputDir)) {
//            Files.createDirectories(outputDir);
//        }
//
//        // 构造 ZIP 文件路径
//        Path zipPath = outputDir.resolve(zipFileName + ".zip");
//
//        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipPath.toFile()))) {
//            for (int i = 0; i < filePaths.size(); i++) {
//                String aliasPath = aliasFileList.get(i).replace('\\', '/');
//                String sourcePath = filePaths.get(i);
//
//                zos.putNextEntry(new ZipEntry(aliasPath));
//
//                if (StringUtils.isEmpty(sourcePath) || !Files.exists(Paths.get(sourcePath))) {
//                    log.warn("文件不存在或路径为空：{}，写入空文件", sourcePath);
//                    zos.write(new byte[0]);
//                } else {
//                    log.info("添加文件到压缩包: {} -> {}", sourcePath, aliasPath);
//                    Files.copy(Paths.get(sourcePath), zos);
//                }
//
//                zos.closeEntry();
//            }
//        }
//
//        return zipPath.toAbsolutePath().toString();
//    }


/*   public static void main(String[] args) throws IOException {
        // 测试一下zipFiles方法
        List<String> filePaths = Arrays.asList("/Volumes/MOVESPEED/work/temp/会议纪要.txt", "/Volumes/MOVESPEED/work/temp/showdoc.doc","");
        List<String> aliasFileList = Arrays.asList("/1/1.txt", "/2/1.doc","/3/1.txt");
        String zipFilePath = "/Volumes/MOVESPEED/work/temp/over/";
        String zipFileName = "testZip";
            zipFiles(filePaths, aliasFileList, zipFilePath, zipFileName);
            System.out.println("ZIP文件已生成：" + zipFileName + ".zip");
    }*/

}
