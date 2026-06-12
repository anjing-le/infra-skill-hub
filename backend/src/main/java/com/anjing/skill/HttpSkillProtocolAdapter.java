package com.anjing.skill;

import com.anjing.entity.SkillRegistry;
import com.anjing.model.request.SkillInvokeRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Component
public class HttpSkillProtocolAdapter implements SkillProtocolAdapter {

    private static final String PROTOCOL = "HTTP";

    private final SkillProtocolMetadataResolver skillProtocolMetadataResolver;
    private final HttpClient httpClient;

    public HttpSkillProtocolAdapter(SkillProtocolMetadataResolver skillProtocolMetadataResolver) {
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
            SkillProtocolOptions options = skillProtocolMetadataResolver.resolveHttp(metadataNode);
            HttpRequest httpRequest = buildRequest(skillRegistry, request, options);
            HttpResponse<String> response = sendWithRetry(httpRequest, options);
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return SkillDispatchResult.success(response.body());
            }
            return SkillDispatchResult.failure(String.format(
                    "HTTP Skill 调用失败: status=%d, body=%s",
                    response.statusCode(),
                    truncate(response.body())
            ));
        } catch (JsonProcessingException e) {
            return SkillDispatchResult.failure("HTTP Skill metadata 或参数非法: " + e.getOriginalMessage());
        } catch (IllegalArgumentException e) {
            return SkillDispatchResult.failure("HTTP Skill endpoint 非法: " + e.getMessage());
        } catch (IOException e) {
            return SkillDispatchResult.failure("HTTP Skill 网络调用失败: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return SkillDispatchResult.failure("HTTP Skill 调用被中断");
        }
    }

    private HttpRequest buildRequest(SkillRegistry skillRegistry, SkillInvokeRequest request, SkillProtocolOptions options) {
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
                .POST(HttpRequest.BodyPublishers.ofString(request.getInputPayload(), StandardCharsets.UTF_8))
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
        throw lastException == null ? new IOException("HTTP Skill 网络调用失败") : lastException;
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
