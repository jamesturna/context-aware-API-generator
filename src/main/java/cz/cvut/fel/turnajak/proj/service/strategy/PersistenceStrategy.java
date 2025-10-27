package cz.cvut.fel.turnajak.proj.service.strategy;

import cz.cvut.fel.turnajak.proj.model.EntityModel;
import cz.cvut.fel.turnajak.proj.service.report.GenerationReport;
import cz.cvut.fel.turnajak.proj.util.TemplateUtils;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;
import java.util.Map;

@Component
public class PersistenceStrategy implements GenerationStrategy {

    @Override public boolean supports(EntityModel entity) {
        Map<String, ?> ctx = entity.getContext();
        return ctx == null || !Boolean.FALSE.equals(ctx.get("persistence"));
    }

    @Override public int order() { return 40; }

    @Override
    public void generate(EntityModel entity, String outputDir, GenerationReport report) {
        TemplateUtils.generateFromTemplate("entity_jpa.ftl", entity, outputDir, entity.getName() + ".java");
        TemplateUtils.generateFromTemplate("repository.ftl", entity, outputDir, entity.getName() + "Repository.java");
        TemplateUtils.generateFromTemplate("service_crud.ftl", entity, outputDir, entity.getName() + "CrudService.java");

        var cfgFile = new File(outputDir, "AuditingConfig.java");
        if (!cfgFile.exists()) {
            Map<String, ?> ctx = entity.getContext();
            if (ctx != null && Boolean.TRUE.equals(ctx.get("audit"))) {
                TemplateUtils.generateFromTemplate("auditing_config.ftl", entity, outputDir, "AuditingConfig.java");
            }
        }

        report.addDecision(getClass().getSimpleName(), "Generated JPA entity+repo+CRUD (audit config once if audit=true)",
                List.of("entity_jpa.ftl","repository.ftl","service_crud.ftl","auditing_config.ftl?once"));
    }
}
