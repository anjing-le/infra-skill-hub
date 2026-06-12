package com.anjing.model.response;

import com.anjing.entity.SkillGovernancePolicy;
import com.anjing.entity.SkillRegistry;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SkillGovernancePolicyVO {

    private Long id;

    private String skillCode;

    private String skillName;

    private String protocol;

    private String skillStatus;

    private Boolean configured;

    private Boolean enabled;

    private String allowedCallerIds;

    private Integer dailyQuota;

    private Integer failureThreshold;

    private Integer circuitOpenMinutes;

    private LocalDateTime circuitOpenedUntil;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    public static SkillGovernancePolicyVO from(SkillGovernancePolicy policy) {
        SkillGovernancePolicyVO vo = new SkillGovernancePolicyVO();
        vo.setId(policy.getId());
        vo.setSkillCode(policy.getSkillCode());
        vo.setConfigured(true);
        vo.setEnabled(policy.getEnabled());
        vo.setAllowedCallerIds(policy.getAllowedCallerIds());
        vo.setDailyQuota(policy.getDailyQuota());
        vo.setFailureThreshold(policy.getFailureThreshold());
        vo.setCircuitOpenMinutes(policy.getCircuitOpenMinutes());
        vo.setCircuitOpenedUntil(policy.getCircuitOpenedUntil());
        vo.setCreateTime(policy.getCreateTime());
        vo.setUpdateTime(policy.getUpdateTime());
        return vo;
    }

    public static SkillGovernancePolicyVO from(SkillGovernancePolicy policy, SkillRegistry skillRegistry) {
        SkillGovernancePolicyVO vo = from(policy);
        fillSkillInfo(vo, skillRegistry);
        return vo;
    }

    public static SkillGovernancePolicyVO defaultFor(String skillCode) {
        SkillGovernancePolicyVO vo = new SkillGovernancePolicyVO();
        vo.setSkillCode(skillCode);
        vo.setConfigured(false);
        vo.setEnabled(true);
        return vo;
    }

    public static SkillGovernancePolicyVO defaultFor(SkillRegistry skillRegistry) {
        SkillGovernancePolicyVO vo = defaultFor(skillRegistry.getSkillCode());
        fillSkillInfo(vo, skillRegistry);
        return vo;
    }

    private static void fillSkillInfo(SkillGovernancePolicyVO vo, SkillRegistry skillRegistry) {
        vo.setSkillCode(skillRegistry.getSkillCode());
        vo.setSkillName(skillRegistry.getSkillName());
        vo.setProtocol(skillRegistry.getProtocol());
        vo.setSkillStatus(skillRegistry.getStatus());
    }
}
