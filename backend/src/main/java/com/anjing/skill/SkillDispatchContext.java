package com.anjing.skill;

import com.anjing.entity.SkillRegistry;
import com.anjing.model.request.SkillInvokeRequest;
import lombok.Data;

@Data
public class SkillDispatchContext {

    private SkillRegistry skillRegistry;

    private SkillInvokeRequest request;

    public static SkillDispatchContext of(SkillRegistry skillRegistry, SkillInvokeRequest request) {
        SkillDispatchContext context = new SkillDispatchContext();
        context.setSkillRegistry(skillRegistry);
        context.setRequest(request);
        return context;
    }
}
