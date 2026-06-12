package com.anjing.model.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SkillInvocationStatsVO {

    private String skillCode;

    private Long totalCalls;

    private Long successCalls;

    private Long failedCalls;

    private LocalDateTime lastInvokedAt;

    public static SkillInvocationStatsVO of(String skillCode, Long totalCalls, Long successCalls, Long failedCalls, LocalDateTime lastInvokedAt) {
        SkillInvocationStatsVO vo = new SkillInvocationStatsVO();
        vo.setSkillCode(skillCode);
        vo.setTotalCalls(totalCalls);
        vo.setSuccessCalls(successCalls);
        vo.setFailedCalls(failedCalls);
        vo.setLastInvokedAt(lastInvokedAt);
        return vo;
    }
}
