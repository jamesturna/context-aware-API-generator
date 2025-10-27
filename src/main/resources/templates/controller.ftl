[#ftl output_format="plainText" strip_whitespace=true]
package ${basePackage}.controller;

import ${basePackage}.dto.${entity.name}Dto;
import ${basePackage}.mapper.${entity.name}Mapper;
import ${basePackage}.service.${entity.name}CrudService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/${entity.name?lower_case}s")
public class ${entity.name}Controller {

    private final ${entity.name}CrudService service;
    private final ${entity.name}Mapper mapper;

    public ${entity.name}Controller(${entity.name}CrudService service, ${entity.name}Mapper mapper) {
    this.service = service;
    this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<List<${entity.name}Dto>> getAll() {
        return ResponseEntity.ok(mapper.toDtoList(service.getAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<${entity.name}Dto> getById(@PathVariable Long id) {
        var entity = service.getById(id);
        if (entity == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(mapper.toDto(entity));
    }

    @PostMapping
    public ResponseEntity<${entity.name}Dto> create(@RequestBody ${entity.name}Dto body) {
        var created = service.create(mapper.toEntity(body));
        var dto = mapper.toDto(created);
        return ResponseEntity.created(URI.create("/api/${entity.name?lower_case}s/" + getId(created))).body(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<${entity.name}Dto> update(@PathVariable Long id, @RequestBody ${entity.name}Dto body) {
        var updated = service.update(id, mapper.toEntity(body));
        return ResponseEntity.ok(mapper.toDto(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private static Long getId(Object entity) {
        try {
            var m = entity.getClass().getMethod("getId");
            Object v = m.invoke(entity);
            return (v instanceof Long) ? (Long) v : null;
        } catch (Exception e) {
            return null;
        }
    }
}
