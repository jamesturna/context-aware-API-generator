package ${basePackage}.mapper;

import ${basePackage}.entity.${entity.name};
import ${basePackage}.dto.${entity.name}Dto;
import org.mapstruct.Mapper;
import java.util.List;

@Mapper(componentModel = "spring")
public interface ${entity.name}Mapper {
    ${entity.name}Dto toDto(${entity.name} entity);
    ${entity.name} toEntity(${entity.name}Dto dto);
    List<${entity.name}Dto> toDtoList(List<${entity.name}> list);
}