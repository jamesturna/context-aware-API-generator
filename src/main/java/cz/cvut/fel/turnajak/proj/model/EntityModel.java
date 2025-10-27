package cz.cvut.fel.turnajak.proj.model;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class EntityModel {
    private String name;
    private List<FieldModel> fields;
    private Map<String, Object> context; // context block
}
