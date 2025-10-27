package cz.cvut.fel.turnajak.proj.util;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ValidationIssue {

    public enum Level { ERROR, WARN }

    private final Level level;
    private final String path;
    private final String code;
    private final String message;

    public ValidationIssue(Level level, String path, String code, String message) {
        this.level = level;
        this.path = path;
        this.code = code;
        this.message = message;
    }

    public static ValidationIssue error(String path, String code, String message) {
        return new ValidationIssue(Level.ERROR, path, code, message);
    }

    public static ValidationIssue warn(String path, String code, String message) {
        return new ValidationIssue(Level.WARN, path, code, message);
    }

    public Level getLevel() { return level; }
    public String getPath() { return path; }
    public String getCode() { return code; }
    public String getMessage() { return message; }

    @Override public String toString() {
        return level + "@" + path + " [" + code + "]: " + message;
    }
}
