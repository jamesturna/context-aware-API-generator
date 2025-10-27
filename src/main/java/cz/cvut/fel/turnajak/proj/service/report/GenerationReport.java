package cz.cvut.fel.turnajak.proj.service.report;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class GenerationReport {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final String entity;
    private final List<Decision> decisions = new ArrayList<>();

    public GenerationReport(String entity) {
        this.entity = entity;
    }

    public void addDecision(String strategy, String reason, List<String> templatesProduced) {
        decisions.add(new Decision(strategy, reason, templatesProduced));
    }

    public void save(String outputDir) {
        try {
            File dir = new File(outputDir);
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, entity + "_generation_report.json");
            MAPPER.writerWithDefaultPrettyPrinter().writeValue(out, this);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save generation report for " + entity, e);
        }
    }

    // DTO
    public static class Decision {
        public String strategy;
        public String reason;
        public List<String> templates;

        public Decision() {}

        public Decision(String strategy, String reason, List<String> templates) {
            this.strategy = strategy;
            this.reason = reason;
            this.templates = templates;
        }
    }

    public String getEntity() { return entity; }
    public List<Decision> getDecisions() { return decisions; }
}

