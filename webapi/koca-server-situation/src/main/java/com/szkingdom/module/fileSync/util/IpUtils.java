package com.szkingdom.module.fileSync.util;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * IP地址工具类
 */
public class IpUtils {

    /**
     * 判断字符串是否是IP地址（支持IPv4和IPv6）
     */

    public static boolean isIpAddress(String host) {
        if (host == null || host.isBlank()) {
            return false;
        }

        // 快速判断常见的localhost
        if ("localhost".equals(host) || "127.0.0.1".equals(host) || "::1".equals(host)) {
            return true;
        }

        try {
            InetAddress address = InetAddress.getByName(host);
            return host.equals(address.getHostAddress());
        } catch (UnknownHostException e) {
            return false;
        }
    }
}