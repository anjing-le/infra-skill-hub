package com.anjing.model.response;

import com.anjing.config.properties.SkillGovernanceProperties;
import lombok.Data;

@Data
public class SkillGovernancePolicyTemplateVO {

    private Boolean enabled;

    private String allowedCallerIds;

    private Integer dailyQuota;

    private Integer failureThreshold;

    private Integer circuitOpenMinutes;

    public static SkillGovernancePolicyTemplateVO from(SkillGovernanceProperties.DefaultPolicy defaultPolicy) {
        SkillGovernancePolicyTemplateVO vo = new SkillGovernancePolicyTemplateVO();
        vo.setEnabled(defaultPolicy.isEnabled());
        vo.setAllowedCallerIds(defaultPolicy.getAllowedCallerIds());
        vo.setDailyQuota(defaultPolicy.getDailyQuota());
        vo.setFailureThreshold(defaultPolicy.getFailureThreshold());
        vo.setCircuitOpenMinutes(defaultPolicy.getCircuitOpenMinutes());
        return vo;
    }
}
