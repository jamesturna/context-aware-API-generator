package cz.cvut.fel.turnajak.proj.service.strategy;

import cz.cvut.fel.turnajak.proj.model.EntityModel;
import cz.cvut.fel.turnajak.proj.service.report.GenerationReport;
import cz.cvut.fel.turnajak.proj.util.TemplateUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class SecureStrategy implements GenerationStrategy {

    @Override
    public boolean supports(EntityModel entity) {
        Map<String, ?> ctx = entity.getContext();
        Object v = (ctx == null) ? null : ctx.get("security");
        return Boolean.TRUE.equals(v);
    }

    @Override
    public int order() {
        return 10;
    }

    @Override
    public void generate(EntityModel entity, String outputDir, GenerationReport report) {
        String template = "controller_secure.ftl";
        String fileName = entity.getName() + "Controller.java";
        TemplateUtils.generateFromTemplate(template, entity, outputDir, fileName);
        report.addDecision(getClass().getSimpleName(), "context.security=true",
                List.of(template));
    }
}
