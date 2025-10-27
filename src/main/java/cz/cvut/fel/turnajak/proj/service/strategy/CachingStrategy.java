package cz.cvut.fel.turnajak.proj.service.strategy;

import cz.cvut.fel.turnajak.proj.model.EntityModel;
import cz.cvut.fel.turnajak.proj.service.report.GenerationReport;
import cz.cvut.fel.turnajak.proj.util.TemplateUtils;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;
import java.util.Map;

@Component
public class CachingStrategy implements GenerationStrategy {

    @Override
    public boolean supports(EntityModel entity) {
        Map<String, ?> ctx = entity.getContext();
        Object v = (ctx == null) ? null : ctx.get("caching");
        return Boolean.TRUE.equals(v);
    }

    @Override
    public int order() {
        return 30;
    }

    @Override
    public void generate(EntityModel entity, String outputDir, GenerationReport report) {
        String svcTemplate = "service_cache.ftl";
        String svcFile = entity.getName() + "Service.java";
        TemplateUtils.generateFromTemplate(svcTemplate, entity, outputDir, svcFile);

        File cfg = new File(outputDir, "CacheConfig.java");
        if (!cfg.exists()) {
            String cfgTemplate = "cache_config.ftl";
            String cfgFile = "CacheConfig.java";
            TemplateUtils.generateFromTemplate(cfgTemplate, entity, outputDir, cfgFile);
        }

        report.addDecision(getClass().getSimpleName(), "context.caching=true",
                List.of(svcTemplate, "cache_config.ftl?once"));
    }
}
