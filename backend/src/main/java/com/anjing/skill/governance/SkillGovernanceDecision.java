package com.anjing.skill.governance;

import lombok.Data;

@Data
public class SkillGovernanceDecision {

    private boolean allowed;

    private String reason;

    public static SkillGovernanceDecision allow() {
        SkillGovernanceDecision decision = new SkillGovernanceDecision();
        decision.setAllowed(true);
        return decision;
    }

    public static SkillGovernanceDecision reject(String reason) {
        SkillGovernanceDecision decision = new SkillGovernanceDecision();
        decision.setAllowed(false);
        decision.setReason(reason);
        return decision;
    }
}
