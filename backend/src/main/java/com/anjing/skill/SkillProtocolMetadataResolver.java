package com.anjing.skill;

import com.anjing.config.properties.SkillProtocolProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class SkillProtocolMetadataResolver {

    private static final int MIN_TIMEOUT_MS = 1000;
    private static final int MAX_TIMEOUT_MS = 120000;
    private static final int MAX_RETRY_TIMES = 3;
    private static final String HEADER_NAME_PATTERN = "^[A-Za-z0-9][A-Za-z0-9._-]*$";

    private final ObjectMapper objectMapper;
    private final SkillProtocolProperties skillProtocolProperties;
    private final SkillCredentialResolver skillCredentialResolver;

    public JsonNode readMetadata(String metadata) throws JsonProcessingException {
        if (metadata == null || metadata.isBlank()) {
            return objectMapper.createObjectNode();
        }
        JsonNode node = objectMapper.readTree(metadata);
        if (!node.isObject()) {
            throw new IllegalArgumentException("metadata 必须是 JSON 对象");
        }
        return node;
    }

    public JsonNode readMergedMetadata(String protocolConfig, String metadata) throws JsonProcessingException {
        ObjectNode mergedNode = objectMapper.createObjectNode();
        mergeObject(mergedNode, readMetadata(protocolConfig));
        mergeObject(mergedNode, readMetadata(metadata));
        return mergedNode;
    }

    public SkillProtocolOptions resolveHttp(JsonNode metadataNode) {
        return resolve(
                metadataNode,
                skillProtocolProperties.getHttp().getRequestTimeoutMs(),
                skillProtocolProperties.getHttp().getRetryTimes()
        );
    }

    public SkillProtocolOptions resolveMcp(JsonNode metadataNode) {
        return resolve(
                metadataNode,
                skillProtocolProperties.getMcp().getRequestTimeoutMs(),
                skillProtocolProperties.getMcp().getRetryTimes()
        );
    }

    public int connectTimeoutMs() {
        return clamp(skillProtocolProperties.getConnectTimeoutMs(), MIN_TIMEOUT_MS, MAX_TIMEOUT_MS);
    }

    private SkillProtocolOptions resolve(JsonNode metadataNode, int defaultRequestTimeoutMs, int defaultRetryTimes) {
        SkillProtocolOptions options = new SkillProtocolOptions();
        options.setRequestTimeoutMs(resolveInt(metadataNode, defaultRequestTimeoutMs, "requestTimeoutMs", "timeoutMs"));
        options.setRetryTimes(resolveInt(metadataNode, defaultRetryTimes, "retryTimes", "retries"));
        options.setRequestTimeoutMs(clamp(options.getRequestTimeoutMs(), MIN_TIMEOUT_MS, MAX_TIMEOUT_MS));
        options.setRetryTimes(clamp(options.getRetryTimes(), 0, MAX_RETRY_TIMES));
        skillCredentialResolver.applyCredentialRef(options, resolveText(metadataNode, "credentialRef"));
        mergeAuthorization(options, resolveText(metadataNode, "authorization"));
        options.getHeaders().putAll(resolveHeaders(metadataNode));
        return options;
    }

    private void mergeAuthorization(SkillProtocolOptions options, String authorization) {
        if (authorization != null && !authorization.isBlank()) {
            options.setAuthorization(authorization);
        }
    }

    private void mergeObject(ObjectNode targetNode, JsonNode sourceNode) {
        Iterator<Map.Entry<String, JsonNode>> fields = sourceNode.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> field = fields.next();
            String fieldName = field.getKey();
            JsonNode sourceValue = field.getValue();
            if ("headers".equals(fieldName) && sourceValue != null && sourceValue.isObject()) {
                ObjectNode targetHeaders = targetNode.has("headers") && targetNode.get("headers").isObject()
                        ? (ObjectNode) targetNode.get("headers")
                        : targetNode.putObject("headers");
                mergeObject(targetHeaders, sourceValue);
            } else {
                targetNode.set(fieldName, sourceValue);
            }
        }
    }

    private int resolveInt(JsonNode metadataNode, int defaultValue, String... fieldNames) {
        for (String fieldName : fieldNames) {
            if (metadataNode.hasNonNull(fieldName) && metadataNode.get(fieldName).canConvertToInt()) {
                return metadataNode.get(fieldName).asInt();
            }
        }
        return defaultValue;
    }

    private String resolveText(JsonNode metadataNode, String fieldName) {
        if (metadataNode.hasNonNull(fieldName) && !metadataNode.get(fieldName).asText().isBlank()) {
            return metadataNode.get(fieldName).asText();
        }
        return null;
    }

    private Map<String, String> resolveHeaders(JsonNode metadataNode) {
        Map<String, String> headers = new LinkedHashMap<>();
        if (!metadataNode.hasNonNull("headers")) {
            return headers;
        }
        JsonNode headersNode = metadataNode.get("headers");
        if (!headersNode.isObject()) {
            throw new IllegalArgumentException("metadata.headers 必须是 JSON 对象");
        }

        Iterator<Map.Entry<String, JsonNode>> fields = headersNode.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> field = fields.next();
            String headerName = field.getKey();
            JsonNode headerValueNode = field.getValue();
            if (!isValidHeaderName(headerName)) {
                throw new IllegalArgumentException("metadata.headers 包含非法 Header 名称: " + headerName);
            }
            if (headerValueNode == null || headerValueNode.isNull()) {
                continue;
            }
            String headerValue = headerValueNode.asText();
            if (!headerValue.isBlank()) {
                headers.put(headerName, headerValue);
            }
        }
        return headers;
    }

    private boolean isValidHeaderName(String headerName) {
        return headerName != null && !headerName.isBlank() && headerName.matches(HEADER_NAME_PATTERN);
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
