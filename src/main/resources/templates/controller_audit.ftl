package ${basePackage}.controller;

import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/${entity.name?lower_case}")
public class ${entity.name}Controller {

    private static final Logger logger = LoggerFactory.getLogger(${entity.name}Controller.class);

    @GetMapping
    public String get${entity.name}() {
        logger.info("GET /api/${entity.name?lower_case} called");
        return "Audit-enabled ${entity.name} endpoint";
    }
}
