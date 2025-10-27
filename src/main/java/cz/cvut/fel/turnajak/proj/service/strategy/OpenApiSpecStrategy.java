package cz.cvut.fel.turnajak.proj.service.strategy;

import cz.cvut.fel.turnajak.proj.model.EntityModel;
import cz.cvut.fel.turnajak.proj.service.report.GenerationReport;
import cz.cvut.fel.turnajak.proj.util.TemplateUtils;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OpenApiSpecStrategy implements GenerationStrategy {

    @Override
    public boolean supports(EntityModel entity) {
        return true;
    }

    @Override
    public int order() {
        return 80;
    }

    @Override
    public void generate(EntityModel entity, String outputDir, GenerationReport report) {
        String template = "openapi.ftl";
        String fileName = entity.getName().toLowerCase() + "-openapi.yaml";
        TemplateUtils.generateFromTemplate(template, entity, outputDir, fileName);
        report.addDecision(getClass().getSimpleName(), "always generate OpenAPI spec",
                List.of(template));
    }
}

