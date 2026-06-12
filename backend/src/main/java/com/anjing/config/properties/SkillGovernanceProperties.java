package com.anjing.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app.skill-governance")
public class SkillGovernanceProperties {

    private DefaultPolicy defaultPolicy = new DefaultPolicy();

    @Data
    public static class DefaultPolicy {

        private boolean enabled = true;

        private String allowedCallerIds;

        private Integer dailyQuota;

        private Integer failureThreshold;

        private Integer circuitOpenMinutes = 5;
    }
}
