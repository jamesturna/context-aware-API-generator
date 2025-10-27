package cz.cvut.fel.turnajak.proj.controller;

import cz.cvut.fel.turnajak.proj.model.ApiModel;
import cz.cvut.fel.turnajak.proj.service.CodeGenerationService;
import cz.cvut.fel.turnajak.proj.service.report.GenerationReport;
import cz.cvut.fel.turnajak.proj.util.ContextResolver;
import cz.cvut.fel.turnajak.proj.util.ModelValidator;
import cz.cvut.fel.turnajak.proj.util.ValidationIssue;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/generator")
public class GeneratorController {

    private final CodeGenerationService generator;
    private final ModelValidator validator;
    private final ContextResolver resolver;

    public GeneratorController(CodeGenerationService generator, ModelValidator validator, ContextResolver resolver) {
        this.generator = generator;
        this.validator = validator;
        this.resolver = resolver;
    }

    @PostMapping(value = "/validate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> validateModel(@RequestParam("file") MultipartFile file) throws Exception {
        Path temp = Files.createTempFile("model-", ".yaml");
        try (var in = file.getInputStream()) {
            Files.write(temp, StreamUtils.copyToByteArray(in));
        }

        ApiModel apiModel = generator.loadModel(temp);
        List<ValidationIssue> issues = validator.validate(apiModel);

        // optional
        resolver.enrich(apiModel);

        return ResponseEntity.ok(Map.of("issues", issues));
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> uploadAndGenerate(@RequestParam("file") MultipartFile file,
                                               @RequestParam("outputDir") String outputDir) {
        Path temp = null;
        try {
            temp = Files.createTempFile("model-", ".yaml");
            try (var in = file.getInputStream()) {
                Files.write(temp, StreamUtils.copyToByteArray(in));
            }

            ApiModel apiModel = generator.loadModel(temp);

            // optional
            resolver.enrich(apiModel);

            GenerationReport report = generator.generateAll(apiModel, Path.of(outputDir));
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.status(500).contentType(MediaType.TEXT_PLAIN)
                    .body("Generation error: " + e.getMessage());
        } finally {
            if (temp != null) try { Files.deleteIfExists(temp); } catch (Exception ignored) {}
        }
    }
}
