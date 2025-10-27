package cz.cvut.fel.turnajak.proj.util;

import cz.cvut.fel.turnajak.proj.model.ApiModel;
import cz.cvut.fel.turnajak.proj.model.EntityModel;
import cz.cvut.fel.turnajak.proj.model.FieldModel;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;

@Component
public class ContextResolver {

    private static final Set<String> SENSITIVE_EXACT = Set.of(
            "password", "passwd", "secret", "token", "apikey", "api_key"
    );

    private static final Pattern SENSITIVE_PATTERN =
            Pattern.compile("(?i)(pass(word)?|token|secret|api[_-]?key|session|auth)");

    private static final Set<String> AUDIT_FIELD_CANDIDATES = Set.of(
            "createdAt", "updatedAt", "created_at", "updated_at"
    );

    public void enrich(ApiModel apiModel) {
        if (apiModel == null || apiModel.getEntities() == null) return;
        for (EntityModel e : apiModel.getEntities()) {
            Map<String, Object> ctx = resolve(e);
            if (ctx != null) {
                e.setContext(ctx);
            }
        }
    }

    public Map<String, Object> resolve(EntityModel entity) {
        Map<String, Object> ctx = Optional.ofNullable(entity.getContext())
                .map(HashMap::new)
                .orElseGet(HashMap::new);

        // normalize roles (method -> list of roles)
        Map<String, List<String>> roles = normalizeRoles(ctx.get("roles"));
        if (roles != null && !roles.isEmpty()) {
            ctx.put("roles", roles);
            ctx.putIfAbsent("security", true);
        }

        // infer security from fields if not set
        if (!asBool(ctx.get("security")) && hasSensitiveField(entity)) {
            ctx.put("security", true);
        }

        // infer audit if entity could have audit fields
        if (!asBool(ctx.get("audit")) && hasAuditFields(entity)) {
            ctx.put("audit", true);
        }

        // defaults for roles if security is on but roles missing
        if (asBool(ctx.get("security")) && (roles == null || roles.isEmpty())) {
            Map<String, List<String>> defaults = new LinkedHashMap<>();
            defaults.put("get", List.of("USER", "ADMIN"));
            defaults.put("post", List.of("ADMIN"));
            defaults.put("put", List.of("ADMIN"));
            defaults.put("delete", List.of("ADMIN"));
            ctx.put("roles", defaults);
        }

        return ctx;
    }

    @SuppressWarnings("unchecked")
    private Map<String, List<String>> normalizeRoles(Object rolesObj) {
        if (!(rolesObj instanceof Map)) return null;
        Map<String, ?> in = (Map<String, ?>) rolesObj;
        Map<String, List<String>> out = new LinkedHashMap<>();

        for (Map.Entry<String, ?> e : in.entrySet()) {
            String verb = e.getKey();
            Object listObj = e.getValue();
            if (!(listObj instanceof List<?> list)) continue;

            List<String> cleaned = new ArrayList<>();
            for (Object o : list) {
                if (o == null) continue;
                String s = o.toString().trim();
                if (s.isEmpty()) continue;
                cleaned.add(s.toUpperCase(Locale.ROOT));
            }

            if (!cleaned.isEmpty()) {
                out.put(verb == null ? "" : verb.toLowerCase(Locale.ROOT), cleaned);
            }
        }
        return out;
    }

    private boolean hasSensitiveField(EntityModel e) {
        List<FieldModel> fields = Optional.ofNullable(e.getFields()).orElseGet(List::of);
        for (FieldModel f : fields) {
            String name = Optional.ofNullable(f.getName()).orElse("");
            String nameLower = name.toLowerCase(Locale.ROOT);

            if (SENSITIVE_EXACT.contains(nameLower)) return true;
            if (SENSITIVE_PATTERN.matcher(name).find()) return true;
        }
        return false;
    }

    private boolean hasAuditFields(EntityModel e) {
        List<FieldModel> fields = Optional.ofNullable(e.getFields()).orElseGet(List::of);
        for (FieldModel f : fields) {
            String name = Optional.ofNullable(f.getName()).orElse("");
            if (AUDIT_FIELD_CANDIDATES.contains(name)) return true;
        }
        return false;
    }

    private boolean asBool(Object o) {
        return (o instanceof Boolean b) && b;
    }
}
