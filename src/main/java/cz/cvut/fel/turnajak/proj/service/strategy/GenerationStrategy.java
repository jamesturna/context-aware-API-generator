package cz.cvut.fel.turnajak.proj.service.strategy;

import cz.cvut.fel.turnajak.proj.model.EntityModel;
import cz.cvut.fel.turnajak.proj.service.report.GenerationReport;

public interface GenerationStrategy {

    // lower -> sooner
    int order();

    default String name() {
        return getClass().getSimpleName();
    }

    default boolean supports(EntityModel entity) {
        return true;
    }

    void generate(EntityModel entity, String outputDir, GenerationReport report) throws Exception;
}
