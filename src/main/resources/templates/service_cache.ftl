package ${basePackage}.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class ${entity.name}Service {

    @Cacheable("${entity.name?lower_case}s")
    public String fetchAll() {
        // demo impl
        return "Cached result for ${entity.name}";
    }
}
