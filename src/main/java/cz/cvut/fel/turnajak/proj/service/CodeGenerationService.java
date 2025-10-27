package cz.cvut.fel.turnajak.proj.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import cz.cvut.fel.turnajak.proj.model.ApiModel;
import cz.cvut.fel.turnajak.proj.model.EntityModel;
import cz.cvut.fel.turnajak.proj.service.report.GenerationReport;
import cz.cvut.fel.turnajak.proj.service.strategy.GenerationStrategy;
import cz.cvut.fel.turnajak.proj.util.ContextResolver;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class CodeGenerationService {

    private final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());
    private final List<GenerationStrategy> strategies;
    private final ContextResolver contextResolver;

    public CodeGenerationService(List<GenerationStrategy> strategies,
                                 ContextResolver contextResolver) {
        this.strategies = strategies.stream()
                .sorted(Comparator.comparingInt(GenerationStrategy::order))
                .toList();
        this.contextResolver = contextResolver;
    }

    public ApiModel loadModel(Path yamlPath) throws Exception {
        return yamlMapper.readValue(yamlPath.toFile(), ApiModel.class);
    }

    public GenerationReport generateAll(ApiModel apiModel, Path outputDir) throws Exception {
        GenerationReport report = new GenerationReport("generateAll");
        for (EntityModel e : apiModel.getEntities()) {
            generateOne(e, outputDir, report);
        }
        return report;
    }

    public void generateOne(EntityModel entity, Path outputDir, GenerationReport report) throws Exception {
        Map<String, Object> resolved = contextResolver.resolve(entity);
        if (resolved != null) {
            entity.setContext(resolved);
        }
        for (GenerationStrategy s : strategies) {
            if (s.supports(entity)) {
                s.generate(entity, outputDir.toString(), report);
            }
        }
    }
}
