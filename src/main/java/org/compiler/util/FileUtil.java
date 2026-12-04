package org.compiler.util;

import java.net.URL;

/**
 **/
public class FileUtil {

    /**
     * 获取类路径下文件的绝对路径
     * @param filename
     * @return
     */
    public static String getAbsolute(String filename){
        URL url = Thread.currentThread().getContextClassLoader().getResource(filename);
        if (url == null) throw new IllegalArgumentException("资源不存在 " + filename);
        try {
            return java.nio.file.Paths.get(url.toURI()).toString();
        } catch (java.net.URISyntaxException e) {
            throw new IllegalArgumentException("无效资源路径 " + filename, e);
        }
    }
}
