package com.anjing.skill;

import com.anjing.entity.SkillRegistry;
import com.anjing.skill.internal.InternalSkillHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class InternalSkillProtocolAdapter implements SkillProtocolAdapter {

    private static final String PROTOCOL = "INTERNAL";

    private final List<InternalSkillHandler> internalSkillHandlers;

    @Override
    public boolean supports(String protocol) {
        return PROTOCOL.equals(protocol);
    }

    @Override
    public SkillDispatchResult dispatch(SkillDispatchContext context) {
        SkillRegistry skillRegistry = context.getSkillRegistry();
        return internalSkillHandlers.stream()
                .filter(handler -> handler.supports(skillRegistry.getEndpoint()))
                .findFirst()
                .map(handler -> safelyHandle(handler, context))
                .orElseGet(() -> SkillDispatchResult.failure("INTERNAL Skill handler 未找到: " + skillRegistry.getEndpoint()));
    }

    private SkillDispatchResult safelyHandle(InternalSkillHandler handler, SkillDispatchContext context) {
        try {
            return handler.handle(context);
        } catch (RuntimeException e) {
            return SkillDispatchResult.failure("INTERNAL Skill 调用异常: " + e.getMessage());
        }
    }
}
