package com.anjing.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillInvokeCallerContext {

    private static final String CALLER_PREFIX = "caller:";
    private static final String USER_PREFIX = "user:";
    private static final String USER_NAME_PREFIX = "userName:";
    private static final String ROLE_PREFIX = "role:";

    private String headerCallerId;

    private String userId;

    private String userName;

    private String roles;

    public static SkillInvokeCallerContext empty() {
        return SkillInvokeCallerContext.builder().build();
    }

    public List<String> identityTokens(String effectiveCallerId) {
        Set<String> tokens = new LinkedHashSet<>();
        addRawToken(tokens, effectiveCallerId);
        addPrefixedToken(tokens, CALLER_PREFIX, effectiveCallerId);
        addRawToken(tokens, headerCallerId);
        addPrefixedToken(tokens, CALLER_PREFIX, headerCallerId);
        addPrefixedToken(tokens, USER_PREFIX, userId);
        addPrefixedToken(tokens, USER_NAME_PREFIX, userName);
        splitTokens(roles).forEach(role -> addPrefixedToken(tokens, ROLE_PREFIX, role));
        return List.copyOf(tokens);
    }

    private static void addRawToken(Set<String> tokens, String value) {
        if (value != null && !value.isBlank()) {
            tokens.add(value.trim());
        }
    }

    private static void addPrefixedToken(Set<String> tokens, String prefix, String value) {
        if (value != null && !value.isBlank()) {
            tokens.add(prefix + value.trim());
        }
    }

    private static List<String> splitTokens(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split("[,;\\s]+"))
                .map(String::trim)
                .filter(token -> !token.isBlank())
                .toList();
    }
}
