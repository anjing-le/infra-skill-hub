package com.anjing.model.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SkillGovernancePolicyRequest {

    private Boolean enabled = true;

    @Size(max = 2000, message = "调用方白名单不能超过2000个字符")
    private String allowedCallerIds;

    @Min(value = 1, message = "每日配额必须大于0")
    private Integer dailyQuota;

    @Min(value = 1, message = "失败熔断阈值必须大于0")
    private Integer failureThreshold;

    @Min(value = 1, message = "熔断打开时长必须大于0")
    private Integer circuitOpenMinutes;
}
