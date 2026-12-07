package com.szkingdom.audit.util;
import freemarker.template.Configuration;
import freemarker.template.Template;
import java.io.StringWriter;
import java.util.Map;

/**
 * @Classname: FreeMarkerUtils
 * @Description: 模板引擎
 * @Date: 1/13/25 8:37 PM
 * @Created by LiGuangqiao
 */
public class FreeMarkerUtils {
    private static final Configuration cfg;

    static {
        cfg = new Configuration(Configuration.VERSION_2_3_31);
        // 设置加载模板文件的目录
        cfg.setClassLoaderForTemplateLoading(FreeMarkerUtils.class.getClassLoader(), "/template");
        // 设置默认编码
        cfg.setDefaultEncoding("UTF-8");
    }

    public static <T>  String generateHtml(String tplName,T dataModel) throws Exception {
        Template template = cfg.getTemplate(tplName);
        try (StringWriter out = new StringWriter()) {
            template.process(dataModel, out);
            return out.toString();
        }
    }
}
