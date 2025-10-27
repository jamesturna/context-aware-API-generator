[#ftl output_format="plainText" strip_whitespace=true]
package ${basePackage}.controller;

import ${basePackage}.dto.${entity.name}Dto;
import ${basePackage}.mapper.${entity.name}Mapper;
import ${basePackage}.service.${entity.name}CrudService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;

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

[#assign rolesMap   = (entity.context["roles"])!{} /]
[#assign getRoles    = (rolesMap["get"])![] /]
[#assign postRoles   = (rolesMap["post"])![] /]
[#assign putRoles    = (rolesMap["put"])![] /]
[#assign deleteRoles = (rolesMap["delete"])![] /]

[#macro preAuth roles]
    [#assign safe = [] /]
    [#list (roles![]) as rr]
        [#if rr?? && rr?is_string && rr?string?trim?has_content]
            [#assign safe = safe + [ rr?string?trim ] /]
        [/#if]
    [/#list]
    [#if safe?size == 0]
        hasRole('USER')
      [#else]
        hasAnyRole('[#list safe as s][#if s?index>0]', '[/#if]${s}[/#list]')
      [/#if]
[/#macro]

    @PreAuthorize("[@preAuth roles=getRoles /]")
    @GetMapping
    public ResponseEntity<List<${entity.name}Dto>> getAll() {
        return ResponseEntity.ok(mapper.toDtoList(service.getAll()));
    }

    @PreAuthorize("[@preAuth roles=getRoles /]")
    @GetMapping("/{id}")
    public ResponseEntity<${entity.name}Dto> getById(@PathVariable Long id) {
        var entity = service.getById(id);
        if (entity == null) return ResponseEntity.notFound().bu
