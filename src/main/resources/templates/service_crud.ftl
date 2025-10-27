package ${basePackage}.service;

import ${basePackage}.entity.${entity.name};
import ${basePackage}.repository.${entity.name}Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ${entity.name}CrudService {

    private final ${entity.name}Repository repo;

    public ${entity.name}CrudService(${entity.name}Repository repo) {
        this.repo = repo;
    }

    public ${entity.name} create(${entity.name} e){ return repo.save(e); }

    @Transactional(readOnly = true)
    public List<${entity.name}> getAll(){ return repo.findAll(); }

    @Transactional(readOnly = true)
    public ${entity.name} getById(Long id){ return repo.findById(id).orElse(null); }

    public ${entity.name} update(Long id, ${entity.name} e){
        e.setId(id); // vyžaduje, aby entita měla setId
        return repo.save(e);
    }

    public void delete(Long id){ repo.deleteById(id); }
}
