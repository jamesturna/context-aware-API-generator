package cz.cvut.fel.turnajak.proj.service.strategy;

import cz.cvut.fel.turnajak.proj.model.EntityModel;
import cz.cvut.fel.turnajak.proj.service.report.GenerationReport;
import cz.cvut.fel.turnajak.proj.util.TemplateUtils;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DtoStrategy implements GenerationStrategy {

    @Override public boolean supports(EntityModel entity) { return true; } // always

    @Override public int order() { return 50; }

    @Override
    public void generate(EntityModel entity, String outputDir, GenerationReport report) {
        TemplateUtils.generateFromTemplate("dto.ftl", entity, outputDir, entity.getName() + "Dto.java");
        TemplateUtils.generateFromTemplate("mapper.ftl", entity, outputDir, entity.getName() + "Mapper.java");
        report.addDecision(getClass().getSimpleName(), "Generated DTO + MapStruct mapper",
                List.of("dto.ftl","mapper.ftl"));
    }
}
