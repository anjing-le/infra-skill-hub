package com.anjing.skill;

public interface SkillProtocolAdapter {

    boolean supports(String protocol);

    SkillDispatchResult dispatch(SkillDispatchContext context);
}
