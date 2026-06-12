package com.anjing.model.response;

import com.anjing.entity.SkillInvocationLog;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SkillInvokeResponse {

    private Long invocationId;

    private String skillCode;

    private String protocol;

    private String status;

    private String outputPayload;

    private String errorMessage;

    private Long durationMs;

    private LocalDateTime createTime;

    public static SkillInvokeResponse from(SkillInvocationLog invocationLog) {
        SkillInvokeResponse response = new SkillInvokeResponse();
        response.setInvocationId(invocationLog.getId());
        response.setSkillCode(invocationLog.getSkillCode());
        response.setProtocol(invocationLog.getProtocol());
        response.setStatus(invocationLog.getStatus());
        response.setOutputPayload(invocationLog.getOutputPayload());
        response.setErrorMessage(invocationLog.getErrorMessage());
        response.setDurationMs(invocationLog.getDurationMs());
        response.setCreateTime(invocationLog.getCreateTime());
        return response;
    }
}
