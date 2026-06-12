package com.anjing.skill;

import com.anjing.entity.SkillRegistry;
import com.anjing.model.request.SkillInvokeRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SkillProtocolDispatcher {

    private final List<SkillProtocolAdapter> adapters;

    public SkillDispatchResult dispatch(SkillRegistry skillRegistry, SkillInvokeRequest request) {
        return adapters.stream()
                .filter(adapter -> adapter.supports(skillRegistry.getProtocol()))
                .findFirst()
                .map(adapter -> adapter.dispatch(SkillDispatchContext.of(skillRegistry, request)))
                .orElseGet(() -> SkillDispatchResult.failure("Skill 协议暂未接入真实适配器: " + skillRegistry.getProtocol()));
    }
}
