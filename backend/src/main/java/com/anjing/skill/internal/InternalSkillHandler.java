package com.anjing.skill.internal;

import com.anjing.skill.SkillDispatchContext;
import com.anjing.skill.SkillDispatchResult;

public interface InternalSkillHandler {

    boolean supports(String endpoint);

    SkillDispatchResult handle(SkillDispatchContext context);
}
