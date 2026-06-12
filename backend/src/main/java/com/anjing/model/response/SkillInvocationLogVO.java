package com.anjing.model.response;

import com.anjing.entity.SkillInvocationLog;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SkillInvocationLogVO {

    private Long id;

    private Long skillId;

    private String skillCode;

    private String protocol;

    private String callerId;

    private String requestId;

    private String inputPayload;

    private String metadata;

    private String outputPayload;

    private String status;

    private String errorMessage;

    private Long durationMs;

    private LocalDateTime createTime;

    public static SkillInvocationLogVO from(SkillInvocationLog invocationLog) {
        SkillInvocationLogVO vo = new SkillInvocationLogVO();
        vo.setId(invocationLog.getId());
        vo.setSkillId(invocationLog.getSkillId());
        vo.setSkillCode(invocationLog.getSkillCode());
        vo.setProtocol(invocationLog.getProtocol());
        vo.setCallerId(invocationLog.getCallerId());
        vo.setRequestId(invocationLog.getRequestId());
        vo.setInputPayload(invocationLog.getInputPayload());
        vo.setMetadata(invocationLog.getMetadata());
        vo.setOutputPayload(invocationLog.getOutputPayload());
        vo.setStatus(invocationLog.getStatus());
        vo.setErrorMessage(invocationLog.getErrorMessage());
        vo.setDurationMs(invocationLog.getDurationMs());
        vo.setCreateTime(invocationLog.getCreateTime());
        return vo;
    }
}
