package com.anjing.skill;

import com.anjing.entity.SkillRegistry;
import com.anjing.model.request.SkillInvokeRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;

@Component
public class McpSkillProtocolAdapter implements SkillProtocolAdapter {

    private static final String PROTOCOL = "MCP";
    private static final String METHOD_TOOLS_CALL = "tools/call";

    private final ObjectMapper objectMapper;
    private final SkillProtocolMetadataResolver skillProtocolMetadataResolver;
    private final HttpClient httpClient;

    public McpSkillProtocolAdapter(ObjectMapper objectMapper, SkillProtocolMetadataResolver skillProtocolMetadataResolver) {
        this.objectMapper = objectMapper;
        this.skillProtocolMetadataResolver = skillProtocolMetadataResolver;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(skillProtocolMetadataResolver.connectTimeoutMs()))
                .build();
    }

    @Override
    public boolean supports(String protocol) {
        return PROTOCOL.equals(protocol);
    }

    @Override
    public SkillDispatchResult dispatch(SkillDispatchContext context) {
        SkillRegistry skillRegistry = context.getSkillRegistry();
        SkillInvokeRequest request = context.getRequest();

        try {
            JsonNode metadataNode = skillProtocolMetadataResolver.readMergedMetadata(skillRegistry.getProtocolConfig(), request.getMetadata());
            SkillProtocolOptions options = skillProtocolMetadataResolver.resolveMcp(metadataNode);
            HttpRequest httpRequest = buildRequest(skillRegistry, request, metadataNode, options);
            HttpResponse<String> response = sendWithRetry(httpRequest, options);
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return SkillDispatchResult.failure(String.format(
                        "MCP Skill 调用失败: status=%d, body=%s",
                        response.statusCode(),
                        truncate(response.body())
                ));
            }
            return parseJsonRpcResponse(response.body());
        } catch (JsonProcessingException e) {
            return SkillDispatchResult.failure("MCP Skill metadata 或参数非法: " + e.getOriginalMessage());
        } catch (IllegalArgumentException e) {
            return SkillDispatchResult.failure("MCP Skill endpoint 或参数非法: " + e.getMessage());
        } catch (IOException e) {
            return SkillDispatchResult.failure("MCP Skill 网络调用失败: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return SkillDispatchResult.failure("MCP Skill 调用被中断");
        }
    }

    private HttpRequest buildRequest(
            SkillRegistry skillRegistry,
            SkillInvokeRequest request,
            JsonNode metadataNode,
            SkillProtocolOptions options
    ) throws JsonProcessingException {
        ObjectNode jsonRpcRequest = objectMapper.createObjectNode();
        jsonRpcRequest.put("jsonrpc", "2.0");
        jsonRpcRequest.put("id", resolveRequestId(request));
        jsonRpcRequest.put("method", METHOD_TOOLS_CALL);

        ObjectNode params = objectMapper.createObjectNode();
        params.put("name", resolveToolName(skillRegistry, metadataNode));
        params.set("arguments", readArguments(request.getInputPayload()));
        jsonRpcRequest.set("params", params);

        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(skillRegistry.getEndpoint()))
                .timeout(options.requestTimeout())
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("X-Skill-Hub-Skill-Code", skillRegistry.getSkillCode());

        addHeaderIfPresent(builder, "X-Skill-Hub-Caller-Id", request.getCallerId());
        addHeaderIfPresent(builder, "X-Skill-Hub-Request-Id", request.getRequestId());
        addHeaderIfPresent(builder, "Authorization", options.getAuthorization());
        options.getHeaders().forEach(builder::setHeader);

        return builder
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(jsonRpcRequest), StandardCharsets.UTF_8))
                .build();
    }

    private HttpResponse<String> sendWithRetry(HttpRequest httpRequest, SkillProtocolOptions options) throws IOException, InterruptedException {
        IOException lastException = null;
        int maxAttempts = options.getRetryTimes() + 1;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            } catch (IOException e) {
                lastException = e;
                if (attempt >= maxAttempts) {
                    break;
                }
            }
        }
        throw lastException == null ? new IOException("MCP Skill 网络调用失败") : lastException;
    }

    private SkillDispatchResult parseJsonRpcResponse(String responseBody) throws JsonProcessingException {
        JsonNode responseNode = objectMapper.readTree(responseBody);
        if (responseNode.hasNonNull("error")) {
            JsonNode errorNode = responseNode.get("error");
            String errorMessage = errorNode.hasNonNull("message")
                    ? errorNode.get("message").asText()
                    : errorNode.toString();
            return SkillDispatchResult.failure("MCP tools/call 返回错误: " + errorMessage);
        }
        if (!responseNode.has("result")) {
            return SkillDispatchResult.failure("MCP tools/call 响应缺少 result");
        }
        return SkillDispatchResult.success(responseBody);
    }

    private JsonNode readArguments(String inputPayload) throws JsonProcessingException {
        JsonNode inputNode = objectMapper.readTree(inputPayload);
        if (inputNode.isObject()) {
            return inputNode;
        }

        ObjectNode wrapper = objectMapper.createObjectNode();
        wrapper.set("input", inputNode);
        return wrapper;
    }

    private String resolveRequestId(SkillInvokeRequest request) {
        return request.getRequestId() == null || request.getRequestId().isBlank()
                ? UUID.randomUUID().toString()
                : request.getRequestId();
    }

    private String resolveToolName(SkillRegistry skillRegistry, JsonNode metadataNode) {
        if (metadataNode.hasNonNull("toolName") && !metadataNode.get("toolName").asText().isBlank()) {
            return metadataNode.get("toolName").asText();
        }
        return skillRegistry.getSkillCode();
    }

    private void addHeaderIfPresent(HttpRequest.Builder builder, String name, String value) {
        if (value != null && !value.isBlank()) {
            builder.header(name, value);
        }
    }

    private String truncate(String text) {
        if (text == null || text.length() <= 500) {
            return text;
        }
        return text.substring(0, 500);
    }
}
