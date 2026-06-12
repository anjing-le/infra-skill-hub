package com.anjing.model.response;

import com.anjing.entity.SkillInvocationLog;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SkillGovernanceMetricsVO {

    private Integer days;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Long totalCalls;

    private Long todayCalls;

    private Long successCalls;

    private Long failedCalls;

    private Long uniqueSkills;

    private Long uniqueCallers;

    private Double successRate;

    private Double averageDurationMs;

    private LocalDateTime lastInvokedAt;

    private List<ProtocolStat> protocolStats;

    private List<SkillStat> topSkills;

    private List<FailureItem> recentFailures;

    public static SkillGovernanceMetricsVO of(
            Integer days,
            LocalDateTime startTime,
            LocalDateTime endTime,
            Long totalCalls,
            Long todayCalls,
            Long successCalls,
            Long failedCalls,
            Long uniqueSkills,
            Long uniqueCallers,
            Double successRate,
            Double averageDurationMs,
            LocalDateTime lastInvokedAt,
            List<ProtocolStat> protocolStats,
            List<SkillStat> topSkills,
            List<FailureItem> recentFailures
    ) {
        SkillGovernanceMetricsVO vo = new SkillGovernanceMetricsVO();
        vo.setDays(days);
        vo.setStartTime(startTime);
        vo.setEndTime(endTime);
        vo.setTotalCalls(totalCalls);
        vo.setTodayCalls(todayCalls);
        vo.setSuccessCalls(successCalls);
        vo.setFailedCalls(failedCalls);
        vo.setUniqueSkills(uniqueSkills);
        vo.setUniqueCallers(uniqueCallers);
        vo.setSuccessRate(successRate);
        vo.setAverageDurationMs(averageDurationMs);
        vo.setLastInvokedAt(lastInvokedAt);
        vo.setProtocolStats(protocolStats);
        vo.setTopSkills(topSkills);
        vo.setRecentFailures(recentFailures);
        return vo;
    }

    @Data
    public static class ProtocolStat {

        private String protocol;

        private Long totalCalls;

        private Long successCalls;

        private Long failedCalls;

        private Double successRate;

        private Double averageDurationMs;

        public static ProtocolStat of(String protocol, Long totalCalls, Long successCalls, Long failedCalls, Double successRate, Double averageDurationMs) {
            ProtocolStat stat = new ProtocolStat();
            stat.setProtocol(protocol);
            stat.setTotalCalls(totalCalls);
            stat.setSuccessCalls(successCalls);
            stat.setFailedCalls(failedCalls);
            stat.setSuccessRate(successRate);
            stat.setAverageDurationMs(averageDurationMs);
            return stat;
        }
    }

    @Data
    public static class SkillStat {

        private String skillCode;

        private Long totalCalls;

        private Long successCalls;

        private Long failedCalls;

        private Double successRate;

        private Double averageDurationMs;

        private LocalDateTime lastInvokedAt;

        public static SkillStat of(
                String skillCode,
                Long totalCalls,
                Long successCalls,
                Long failedCalls,
                Double successRate,
                Double averageDurationMs,
                LocalDateTime lastInvokedAt
        ) {
            SkillStat stat = new SkillStat();
            stat.setSkillCode(skillCode);
            stat.setTotalCalls(totalCalls);
            stat.setSuccessCalls(successCalls);
            stat.setFailedCalls(failedCalls);
            stat.setSuccessRate(successRate);
            stat.setAverageDurationMs(averageDurationMs);
            stat.setLastInvokedAt(lastInvokedAt);
            return stat;
        }
    }

    @Data
    public static class FailureItem {

        private Long id;

        private String skillCode;

        private String protocol;

        private String callerId;

        private String requestId;

        private String errorMessage;

        private LocalDateTime createTime;

        public static FailureItem from(SkillInvocationLog invocationLog) {
            FailureItem item = new FailureItem();
            item.setId(invocationLog.getId());
            item.setSkillCode(invocationLog.getSkillCode());
            item.setProtocol(invocationLog.getProtocol());
            item.setCallerId(invocationLog.getCallerId());
            item.setRequestId(invocationLog.getRequestId());
            item.setErrorMessage(invocationLog.getErrorMessage());
            item.setCreateTime(invocationLog.getCreateTime());
            return item;
        }
    }
}
