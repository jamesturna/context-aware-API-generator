package cz.cvut.fel.turnajak.proj.service.strategy;

import cz.cvut.fel.turnajak.proj.model.EntityModel;
import cz.cvut.fel.turnajak.proj.service.report.GenerationReport;
import cz.cvut.fel.turnajak.proj.util.TemplateUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class BasicStrategy implements GenerationStrategy {

    @Override
    public boolean supports(EntityModel entity) {
        Map<String, ?> ctx = entity.getContext();
        boolean security = ctx != null && Boolean.TRUE.equals(ctx.get("security"));
        boolean audit = ctx != null && Boolean.TRUE.equals(ctx.get("audit"));
        boolean caching = ctx != null && Boolean.TRUE.equals(ctx.get("caching"));
        // basic only when no specific context
        return !(security || audit || caching);
    }

    @Override
    public int order() {
        return 100;
    }

    @Override
    public void generate(EntityModel entity, String outputDir, GenerationReport report) {
        String template = "controller.ftl";
        String fileName = entity.getName() + "Controller.java";
        TemplateUtils.generateFromTemplate(template, entity, outputDir, fileName);
        report.addDecision(getClass().getSimpleName(), "no special context → basic",
                List.of(template));
    }
}
