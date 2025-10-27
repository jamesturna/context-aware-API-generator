package cz.cvut.fel.turnajak.proj.model;

import lombok.Data;

@Data
public class FieldModel {
    private String name;
    private String type;
    private boolean primary;
    private boolean required;
    private boolean unique;
    private boolean sensitive;
    // optional
    private Length length; // min/max

    @Data
    public static class Length {
        private Integer min;
        private Integer max;
    }
}
