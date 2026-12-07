package com.szkingdom.audit.util;


/**
 * @Classname: ZipListener
 * @Description: 文件打包方法监听器接口类
 * @Date: 12/13/24 2:31 PM
 * @Created by LiGuangqiao
 */
public interface ZipListener {
    void onProcess(String zipFileName, int count, int total); // 打包开始事件
}
