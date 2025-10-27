package ${basePackage}.repository;

import ${basePackage}.entity.${entity.name};
import org.springframework.data.jpa.repository.JpaRepository;

public interface ${entity.name}Repository extends JpaRepository<${entity.name}, Long> { }
