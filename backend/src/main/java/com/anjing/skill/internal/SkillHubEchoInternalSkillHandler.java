package com.anjing.skill.internal;

import com.anjing.entity.SkillRegistry;
import com.anjing.model.request.SkillInvokeRequest;
import com.anjing.skill.SkillDispatchContext;
import com.anjing.skill.SkillDispatchResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SkillHubEchoInternalSkillHandler implements InternalSkillHandler {

    public static final String ENDPOINT = "skill-hub.echo";

    private final ObjectMapper objectMapper;

    @Override
    public boolean supports(String endpoint) {
        return ENDPOINT.equals(endpoint);
    }

    @Override
    public SkillDispatchResult handle(SkillDispatchContext context) {
        SkillRegistry skillRegistry = context.getSkillRegistry();
        SkillInvokeRequest request = context.getRequest();

        ObjectNode response = objectMapper.createObjectNode();
        response.put("skillCode", skillRegistry.getSkillCode());
        response.put("endpoint", ENDPOINT);
        response.put("status", "ECHOED");
        response.put("callerId", request.getCallerId());
        response.put("requestId", request.getRequestId());
        response.put("inputPayload", request.getInputPayload());
        response.put("metadata", request.getMetadata());

        try {
            return SkillDispatchResult.success(objectMapper.writeValueAsString(response));
        } catch (JsonProcessingException e) {
            return SkillDispatchResult.failure("INTERNAL Skill 响应序列化失败: " + e.getMessage());
        }
    }
}
