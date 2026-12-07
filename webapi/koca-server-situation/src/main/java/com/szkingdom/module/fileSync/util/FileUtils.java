package com.szkingdom.module.fileSync.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 文件工具类
 * 提供文件MD5计算、目录删除等通用功能
 */
public class FileUtils {
    private static final char[] HEX_CHARS = "0123456789abcdef".toCharArray();

    /**
     * 计算文件MD5
     */
    public static String calculateFileMd5(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file)) {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = fis.read(buffer)) != -1) {
                md.update(buffer, 0, read);
            }
            return bytesToHex(md.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5算法不支持", e);
        }
    }

    /**
     * 计算字节数组MD5
     */
    public static String calculateByteArrayMd5(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            return bytesToHex(md.digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5算法不支持", e);
        }
    }

    /**
     * 递归删除目录及其所有内容
     * @param directory 要删除的目录
     * @throws IOException 删除失败时抛出异常
     */
    public static void deleteDirectory(File directory) throws IOException {
        if (!directory.exists()) {
            return;
        }

        if (!directory.isDirectory()) {
            throw new IOException("不是目录: " + directory.getAbsolutePath());
        }

        File[] files = directory.listFiles();
        if (files == null) {
            throw new IOException("无法读取目录内容: " + directory.getAbsolutePath());
        }

        // 先删除目录中的所有文件和子目录
        for (File file : files) {
            if (file.isDirectory()) {
                deleteDirectory(file);
            } else {
                if (!file.delete()) {
                    throw new IOException("无法删除文件: " + file.getAbsolutePath());
                }
            }
        }

        // 最后删除空目录
        if (!directory.delete()) {
            throw new IOException("无法删除目录: " + directory.getAbsolutePath());
        }
    }


    /**
     * 计算字符串的MD5值
     */
    public static String calculateStringMd5(String str) {
        return calculateByteArrayMd5(str.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 字节数组转十六进制字符串
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(HEX_CHARS[(b >> 4) & 0x0F]);
            sb.append(HEX_CHARS[b & 0x0F]);
        }
        return sb.toString();
    }
}