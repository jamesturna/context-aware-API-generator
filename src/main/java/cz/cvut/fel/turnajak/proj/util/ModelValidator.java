package cz.cvut.fel.turnajak.proj.util;

import cz.cvut.fel.turnajak.proj.model.ApiModel;
import cz.cvut.fel.turnajak.proj.model.EntityModel;
import cz.cvut.fel.turnajak.proj.model.FieldModel;
import cz.cvut.fel.turnajak.proj.util.ValidationIssue.Level;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;

@Component
public class ModelValidator {

    private static final Pattern ENTITY_NAME = Pattern.compile("^[A-Z][A-Za-z0-9_]*$");
    private static final Pattern FIELD_NAME  = Pattern.compile("^[a-z][a-zA-Z0-9_]*$");

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "String", "Integer", "Long", "Double", "BigDecimal", "Boolean",
            "LocalDateTime", "Instant", "OffsetDateTime"
    );

    private static final Set<String> ALLOWED_CONTEXT_KEYS = Set.of(
            "security", "audit", "roles", "caching"
    );

    private static final Set<String> ROLE_METHOD_KEYS = Set.of("get", "post", "put", "delete");

    public List<ValidationIssue> validate(ApiModel model) {
        List<ValidationIssue> out = new ArrayList<>();

        if (model == null) {
            out.add(ValidationIssue.error("$", "MODEL_NULL", "Model is null"));
            return out;
        }

        List<EntityModel> entities = model.getEntities();
        if (entities == null || entities.isEmpty()) {
            out.add(ValidationIssue.error("$.entities", "ENTITIES_EMPTY", "No entities defined"));
            return out;
        }

        Set<String> seenEntityNames = new HashSet<>();
        for (int i = 0; i < entities.size(); i++) {
            EntityModel e = entities.get(i);
            String basePath = "$.entities[" + i + "]";

            if (e.getName() == null || e.getName().isBlank()) {
                out.add(ValidationIssue.error(basePath + ".name", "ENTITY_NAME_EMPTY", "Entity name is required"));
                continue;
            }
            String en = e.getName();
            if (!ENTITY_NAME.matcher(en).matches()) {
                out.add(ValidationIssue.warn(basePath + ".name", "ENTITY_NAME_FORMAT",
                        "Prefer CamelCase starting with uppercase (e.g., 'User', got '" + en + "')"));
            }
            if (!seenEntityNames.add(en)) {
                out.add(ValidationIssue.error(basePath + ".name", "ENTITY_NAME_DUP",
                        "Duplicate entity name '" + en + "'"));
            }

            List<FieldModel> fields = e.getFields();
            if (fields == null || fields.isEmpty()) {
                out.add(ValidationIssue.error(basePath + ".fields", "FIELDS_EMPTY", "Entity must have at least one field"));
                continue;
            }
            validateFields(fields, basePath, out);

            if (!hasIdField(fields)) {
                out.add(ValidationIssue.warn(basePath + ".fields", "ID_MISSING",
                        "No ID field found (name 'id' or primary:true). Some templates may fallback to no @Id."));
            }

            validateContext(e.getContext(), basePath + ".context", out);
        }

        return out;
    }

    private void validateFields(List<FieldModel> fields, String basePath, List<ValidationIssue> out) {
        Set<String> seen = new HashSet<>();
        for (int j = 0; j < fields.size(); j++) {
            FieldModel f = fields.get(j);
            String fPath = basePath + ".fields[" + j + "]";

            if (f.getName() == null || f.getName().isBlank()) {
                out.add(ValidationIssue.error(fPath + ".name", "FIELD_NAME_EMPTY", "Field name is required"));
            } else {
                String fn = f.getName();
                if (!FIELD_NAME.matcher(fn).matches()) {
                    out.add(ValidationIssue.warn(fPath + ".name", "FIELD_NAME_FORMAT",
                            "Prefer lowerCamelCase (e.g., 'firstName', got '" + fn + "')"));
                }
                if (!seen.add(fn)) {
                    out.add(ValidationIssue.error(fPath + ".name", "FIELD_NAME_DUP",
                            "Duplicate field name '" + fn + "' within the entity"));
                }
            }

            if (f.getType() == null || f.getType().isBlank()) {
                out.add(ValidationIssue.error(fPath + ".type", "FIELD_TYPE_EMPTY", "Field type is required"));
            } else if (!ALLOWED_TYPES.contains(f.getType())) {
                out.add(ValidationIssue.warn(fPath + ".type", "FIELD_TYPE_UNKNOWN",
                        "Type '" + f.getType() + "' is not in allowed set " + ALLOWED_TYPES));
            }
        }
    }

    private boolean hasIdField(List<FieldModel> fields) {
        return fields.stream().anyMatch(f -> "id".equals(f.getName()));
    }

    private void validateContext(Map<String, Object> ctx, String basePath, List<ValidationIssue> out) {
        if (ctx == null) return;

        for (String key : ctx.keySet()) {
            if (!ALLOWED_CONTEXT_KEYS.contains(key)) {
                out.add(ValidationIssue.warn(basePath + "." + key, "CTX_KEY_UNKNOWN",
                        "Unknown context key '" + key + "' (allowed: " + ALLOWED_CONTEXT_KEYS + ")"));
            }
        }

        Object security = ctx.get("security");
        if (security != null && !(security instanceof Boolean)) {
            out.add(ValidationIssue.error(basePath + ".security", "CTX_SECURITY_TYPE", "Expected boolean"));
        }
        Object audit = ctx.get("audit");
        if (audit != null && !(audit instanceof Boolean)) {
            out.add(ValidationIssue.error(basePath + ".audit", "CTX_AUDIT_TYPE", "Expected boolean"));
        }

        Object roles = ctx.get("roles");
        if (roles != null) {
            if (!(roles instanceof Map<?, ?> rolesMap)) {
                out.add(ValidationIssue.error(basePath + ".roles", "CTX_ROLES_TYPE",
                        "Expected map {verb: [roles...]}"));
                return;
            }

            for (Map.Entry<?, ?> e : rolesMap.entrySet()) {
                String verb = String.valueOf(e.getKey());
                if (!ROLE_METHOD_KEYS.contains(verb.toLowerCase(Locale.ROOT))) {
                    out.add(ValidationIssue.warn(basePath + ".roles." + verb, "CTX_ROLES_VERB_UNKNOWN",
                            "Unknown verb '" + verb + "' (allowed: " + ROLE_METHOD_KEYS + ")"));
                }
                Object listObj = e.getValue();
                if (!(listObj instanceof List<?> list)) {
                    out.add(ValidationIssue.error(basePath + ".roles." + verb, "CTX_ROLES_VERB_TYPE",
                            "Expected a list of role names"));
                    continue;
                }
                int idx = 0;
                for (Object o : list) {
                    String path = basePath + ".roles." + verb + "[" + idx + "]";
                    if (o == null || o.toString().trim().isEmpty()) {
                        out.add(ValidationIssue.error(path, "CTX_ROLE_EMPTY", "Role must be a non-empty string"));
                    } else if (o.toString().length() > 64) {
                        out.add(ValidationIssue.warn(path, "CTX_ROLE_LEN",
                                "Role name is unusually long (>64 chars)"));
                    }
                    idx++;
                }
            }

            boolean sec = (security instanceof Boolean b) && b;
            if (sec && isEmptyRoles((Map<?, ?>) roles)) {
                out.add(ValidationIssue.warn(basePath + ".roles", "CTX_ROLES_EMPTY_WITH_SECURITY",
                        "security=true but roles are empty; generator will fall back to defaults"));
            }
        }
    }

    private boolean isEmptyRoles(Map<?, ?> rolesMap) {
        if (rolesMap == null || rolesMap.isEmpty()) return true;
        for (Object v : rolesMap.values()) {
            if (v instanceof List<?> l && !l.isEmpty()) return false;
        }
        return true;
    }
}

