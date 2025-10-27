// src/main/java/cz/cvut/fel/turnajak/proj/util/TemplateUtils.java
package cz.cvut.fel.turnajak.proj.util;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateExceptionHandler;

import java.io.File;
import java.io.FileWriter;
import java.util.HashMap;
import java.util.Map;

public class TemplateUtils {

    private static final Configuration cfg = new Configuration(Configuration.VERSION_2_3_32);

    static {
        cfg.setClassLoaderForTemplateLoading(TemplateUtils.class.getClassLoader(), "/templates");
        cfg.setDefaultEncoding("UTF-8");
        cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        cfg.setLogTemplateExceptions(false);
        cfg.setWrapUncheckedExceptions(true);
    }

    public static void generateFromTemplate(String templateName, Object entityModel, String outputDir, String fileName) {
        try {
            Template template = cfg.getTemplate(templateName);
            Map<String, Object> data = new HashMap<>();
            data.put("entity", entityModel);
            data.put("basePackage", "cz.cvut.fel.generated");

            File dir = new File(outputDir);
            if (!dir.exists()) dir.mkdirs();

            try (FileWriter writer = new FileWriter(new File(dir, fileName))) {
                template.process(data, writer);
            }
        } catch (Exception e) {
            Throwable root = e;
            while (root.getCause() != null) root = root.getCause();
            throw new RuntimeException("Template generation failed: " + root.getClass().getSimpleName() + ": " + root.getMessage(), e);
        }
    }
}
