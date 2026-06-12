package com.anjing.skill.governance;

import com.anjing.entity.SkillInvocationLog;
import com.anjing.entity.SkillGovernancePolicy;
import com.anjing.entity.SkillRegistry;
import com.anjing.config.properties.SkillGovernanceProperties;
import com.anjing.model.errorcode.SkillRegistryErrorCode;
import com.anjing.model.exception.BizException;
import com.anjing.model.request.SkillGovernancePolicyApplyDefaultRequest;
import com.anjing.model.request.SkillGovernancePolicyBatchRequest;
import com.anjing.model.request.SkillGovernancePolicyRequest;
import com.anjing.model.request.SkillInvokeCallerContext;
import com.anjing.model.request.SkillInvokeRequest;
import com.anjing.model.request.SkillInvocationLogSearchRequest;
import com.anjing.model.response.SkillCredentialSummaryVO;
import com.anjing.model.response.SkillGovernanceMetricsVO;
import com.anjing.model.response.SkillGovernancePolicyVO;
import com.anjing.model.response.SkillGovernancePolicyTemplateVO;
import com.anjing.model.response.SkillInvocationLogPageVO;
import com.anjing.model.response.SkillInvocationLogVO;
import com.anjing.repository.SkillGovernancePolicyRepository;
import com.anjing.repository.SkillInvocationLogRepository;
import com.anjing.repository.SkillRegistryRepository;
import com.anjing.skill.SkillCredentialResolver;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SkillGovernanceService {

    private static final int DEFAULT_CIRCUIT_OPEN_MINUTES = 5;
    private static final int DEFAULT_METRICS_DAYS = 7;
    private static final int MAX_METRICS_DAYS = 90;
    private static final String INVOKE_SUCCESS = "SUCCESS";
    private static final String INVOKE_FAILED = "FAILED";

    private final SkillGovernancePolicyRepository skillGovernancePolicyRepository;
    private final SkillInvocationLogRepository skillInvocationLogRepository;
    private final SkillRegistryRepository skillRegistryRepository;
    private final SkillCredentialResolver skillCredentialResolver;
    private final SkillGovernanceProperties skillGovernanceProperties;

    @Transactional(readOnly = true)
    public SkillGovernancePolicyTemplateVO defaultPolicyTemplate() {
        return SkillGovernancePolicyTemplateVO.from(skillGovernanceProperties.getDefaultPolicy());
    }

    @Transactional(readOnly = true)
    public List<SkillGovernancePolicyVO> listPolicies() {
        List<SkillRegistry> skills = skillRegistryRepository.findAll(
                Sort.by(Sort.Order.asc("skillCode"), Sort.Order.asc("id"))
        );
        if (skills.isEmpty()) {
            return List.of();
        }

        List<String> skillCodes = skills.stream().map(SkillRegistry::getSkillCode).toList();
        Map<String, SkillGovernancePolicy> policyMap = skillGovernancePolicyRepository.findBySkillCodeIn(skillCodes)
                .stream()
                .collect(Collectors.toMap(SkillGovernancePolicy::getSkillCode, policy -> policy));
        return skills.stream()
                .map(skill -> {
                    SkillGovernancePolicy policy = policyMap.get(skill.getSkillCode());
                    return policy == null
                            ? SkillGovernancePolicyVO.defaultFor(skill)
                            : SkillGovernancePolicyVO.from(policy, skill);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public SkillGovernancePolicyVO detail(String skillCode) {
        SkillRegistry skillRegistry = requireSkill(skillCode);
        return skillGovernancePolicyRepository.findBySkillCode(skillCode)
                .map(policy -> SkillGovernancePolicyVO.from(policy, skillRegistry))
                .orElseGet(() -> SkillGovernancePolicyVO.defaultFor(skillRegistry));
    }

    @Transactional
    public SkillGovernancePolicyVO save(String skillCode, SkillGovernancePolicyRequest request) {
        SkillRegistry skillRegistry = requireSkill(skillCode);
        SkillGovernancePolicy policy = skillGovernancePolicyRepository.findBySkillCode(skillCode)
                .orElseGet(SkillGovernancePolicy::new);

        policy.setSkillCode(skillCode);
        policy.setEnabled(request.getEnabled() == null || request.getEnabled());
        policy.setAllowedCallerIds(blankToNull(request.getAllowedCallerIds()));
        policy.setDailyQuota(request.getDailyQuota());
        policy.setFailureThreshold(request.getFailureThreshold());
        policy.setCircuitOpenMinutes(request.getCircuitOpenMinutes());
        SkillGovernancePolicy saved = skillGovernancePolicyRepository.save(policy);
        return SkillGovernancePolicyVO.from(saved, skillRegistry);
    }

    @Transactional
    public List<SkillGovernancePolicyVO> batchUpdateEnabled(SkillGovernancePolicyBatchRequest request) {
        List<String> skillCodes = normalizeSkillCodes(request.getSkillCodes());
        List<SkillRegistry> skills = skillRegistryRepository.findBySkillCodeIn(skillCodes);
        Map<String, SkillRegistry> skillMap = skills.stream()
                .collect(Collectors.toMap(SkillRegistry::getSkillCode, skill -> skill));
        List<String> missingSkillCodes = skillCodes.stream()
                .filter(skillCode -> !skillMap.containsKey(skillCode))
                .toList();
        if (!missingSkillCodes.isEmpty()) {
            throw new BizException("Skill 不存在: " + String.join(",", missingSkillCodes), SkillRegistryErrorCode.SKILL_NOT_FOUND);
        }

        Map<String, SkillGovernancePolicy> policyMap = skillGovernancePolicyRepository.findBySkillCodeIn(skillCodes)
                .stream()
                .collect(Collectors.toMap(SkillGovernancePolicy::getSkillCode, policy -> policy));
        List<SkillGovernancePolicy> policies = skillCodes.stream()
                .map(skillCode -> {
                    SkillGovernancePolicy policy = policyMap.getOrDefault(skillCode, new SkillGovernancePolicy());
                    policy.setSkillCode(skillCode);
                    policy.setEnabled(request.getEnabled());
                    return policy;
                })
                .toList();
        Map<String, SkillGovernancePolicy> savedMap = skillGovernancePolicyRepository.saveAll(policies)
                .stream()
                .collect(Collectors.toMap(SkillGovernancePolicy::getSkillCode, policy -> policy));
        return skillCodes.stream()
                .map(skillCode -> SkillGovernancePolicyVO.from(savedMap.get(skillCode), skillMap.get(skillCode)))
                .toList();
    }

    @Transactional
    public List<SkillGovernancePolicyVO> batchApplyDefaultPolicy(SkillGovernancePolicyApplyDefaultRequest request) {
        List<String> skillCodes = normalizeSkillCodes(request.getSkillCodes());
        List<SkillRegistry> skills = skillRegistryRepository.findBySkillCodeIn(skillCodes);
        Map<String, SkillRegistry> skillMap = skills.stream()
                .collect(Collectors.toMap(SkillRegistry::getSkillCode, skill -> skill));
        List<String> missingSkillCodes = skillCodes.stream()
                .filter(skillCode -> !skillMap.containsKey(skillCode))
                .toList();
        if (!missingSkillCodes.isEmpty()) {
            throw new BizException("Skill 不存在: " + String.join(",", missingSkillCodes), SkillRegistryErrorCode.SKILL_NOT_FOUND);
        }

        Map<String, SkillGovernancePolicy> policyMap = skillGovernancePolicyRepository.findBySkillCodeIn(skillCodes)
                .stream()
                .collect(Collectors.toMap(SkillGovernancePolicy::getSkillCode, policy -> policy));
        boolean overwrite = request.getOverwrite() == null || request.getOverwrite();
        List<SkillGovernancePolicy> changedPolicies = skillCodes.stream()
                .map(skillCode -> resolveDefaultPolicy(skillCode, policyMap.get(skillCode), overwrite))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
        if (!changedPolicies.isEmpty()) {
            skillGovernancePolicyRepository.saveAll(changedPolicies)
                    .forEach(policy -> policyMap.put(policy.getSkillCode(), policy));
        }

        return skillCodes.stream()
                .map(skillCode -> {
                    SkillGovernancePolicy policy = policyMap.get(skillCode);
                    return policy == null
                            ? SkillGovernancePolicyVO.defaultFor(skillMap.get(skillCode))
                            : SkillGovernancePolicyVO.from(policy, skillMap.get(skillCode));
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public SkillInvocationLogPageVO listInvocations(SkillInvocationLogSearchRequest request) {
        PageRequest pageRequest = PageRequest.of(
                request.getCurrent() - 1,
                request.getSize(),
                Sort.by(Sort.Order.desc("createTime"), Sort.Order.desc("id"))
        );
        Page<SkillInvocationLog> page = skillInvocationLogRepository.findAll(buildInvocationSpecification(request), pageRequest);
        List<SkillInvocationLogVO> records = page.getContent().stream().map(SkillInvocationLogVO::from).toList();
        return SkillInvocationLogPageVO.of(records, request.getCurrent(), request.getSize(), page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public SkillInvocationLogVO invocationDetail(Long id) {
        return skillInvocationLogRepository.findById(id)
                .map(SkillInvocationLogVO::from)
                .orElseThrow(() -> new BizException(SkillRegistryErrorCode.SKILL_INVOCATION_LOG_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<SkillCredentialSummaryVO> credentials() {
        return skillCredentialResolver.listSummaries();
    }

    @Transactional(readOnly = true)
    public SkillGovernanceMetricsVO metrics(Integer days) {
        int normalizedDays = normalizeMetricsDays(days);
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusDays(normalizedDays);

        long totalCalls = skillInvocationLogRepository.countByCreateTimeAfter(startTime);
        long successCalls = skillInvocationLogRepository.countByStatusAndCreateTimeAfter(INVOKE_SUCCESS, startTime);
        long failedCalls = skillInvocationLogRepository.countByStatusAndCreateTimeAfter(INVOKE_FAILED, startTime);
        long todayCalls = skillInvocationLogRepository.countByCreateTimeAfter(startOfToday());
        long uniqueSkills = skillInvocationLogRepository.countDistinctSkillCodeSince(startTime);
        long uniqueCallers = skillInvocationLogRepository.countDistinctCallerIdSince(startTime);
        double averageDurationMs = roundTwo(skillInvocationLogRepository.averageDurationMsSince(startTime));
        LocalDateTime lastInvokedAt = skillInvocationLogRepository.findLastInvokedAtSince(startTime);

        List<SkillGovernanceMetricsVO.ProtocolStat> protocolStats = skillInvocationLogRepository
                .summarizeByProtocolSince(startTime)
                .stream()
                .map(this::toProtocolStat)
                .toList();
        List<SkillGovernanceMetricsVO.SkillStat> topSkills = skillInvocationLogRepository
                .summarizeTopSkillsSince(startTime, PageRequest.of(0, 5))
                .stream()
                .map(this::toSkillStat)
                .toList();
        List<SkillGovernanceMetricsVO.FailureItem> recentFailures = skillInvocationLogRepository
                .findRecentFailures(INVOKE_FAILED, startTime, PageRequest.of(0, 5))
                .stream()
                .map(SkillGovernanceMetricsVO.FailureItem::from)
                .toList();

        return SkillGovernanceMetricsVO.of(
                normalizedDays,
                startTime,
                endTime,
                totalCalls,
                todayCalls,
                successCalls,
                failedCalls,
                uniqueSkills,
                uniqueCallers,
                percentage(successCalls, totalCalls),
                averageDurationMs,
                lastInvokedAt,
                protocolStats,
                topSkills,
                recentFailures
        );
    }

    @Transactional(readOnly = true)
    public SkillGovernanceDecision inspectBeforeInvoke(SkillRegistry skillRegistry, SkillInvokeRequest request) {
        return inspectBeforeInvoke(skillRegistry, request, SkillInvokeCallerContext.empty());
    }

    @Transactional(readOnly = true)
    public SkillGovernanceDecision inspectBeforeInvoke(SkillRegistry skillRegistry, SkillInvokeRequest request, SkillInvokeCallerContext callerContext) {
        Optional<SkillGovernancePolicy> policyOptional = skillGovernancePolicyRepository.findBySkillCode(skillRegistry.getSkillCode());
        if (policyOptional.isEmpty()) {
            return SkillGovernanceDecision.allow();
        }

        SkillGovernancePolicy policy = policyOptional.get();
        if (Boolean.FALSE.equals(policy.getEnabled())) {
            return SkillGovernanceDecision.reject("Skill 调用已被治理策略停用");
        }
        if (isCircuitOpen(policy)) {
            return SkillGovernanceDecision.reject("Skill 熔断中，恢复时间: " + policy.getCircuitOpenedUntil());
        }
        if (!isCallerAllowed(policy, request.getCallerId(), callerContext)) {
            return SkillGovernanceDecision.reject("调用方不在 Skill 白名单内");
        }
        if (isDailyQuotaExceeded(policy)) {
            return SkillGovernanceDecision.reject("Skill 每日调用配额已用尽");
        }

        return SkillGovernanceDecision.allow();
    }

    @Transactional
    public void recordSuccess(String skillCode) {
        skillGovernancePolicyRepository.findBySkillCode(skillCode)
                .ifPresent(policy -> {
                    if (policy.getCircuitOpenedUntil() != null && policy.getCircuitOpenedUntil().isBefore(LocalDateTime.now())) {
                        policy.setCircuitOpenedUntil(null);
                        skillGovernancePolicyRepository.save(policy);
                    }
                });
    }

    @Transactional
    public void recordFailure(String skillCode) {
        skillGovernancePolicyRepository.findBySkillCode(skillCode)
                .ifPresent(policy -> {
                    if (policy.getFailureThreshold() == null || policy.getFailureThreshold() <= 0) {
                        return;
                    }

                    long failedToday = skillInvocationLogRepository.countBySkillCodeAndStatusAndCreateTimeAfter(
                            skillCode,
                            INVOKE_FAILED,
                            startOfToday()
                    );
                    if (failedToday >= policy.getFailureThreshold()) {
                        int openMinutes = policy.getCircuitOpenMinutes() == null
                                ? DEFAULT_CIRCUIT_OPEN_MINUTES
                                : policy.getCircuitOpenMinutes();
                        policy.setCircuitOpenedUntil(LocalDateTime.now().plusMinutes(openMinutes));
                        skillGovernancePolicyRepository.save(policy);
                    }
                });
    }

    private SkillRegistry requireSkill(String skillCode) {
        return skillRegistryRepository.findBySkillCode(skillCode)
                .orElseThrow(() -> new BizException(SkillRegistryErrorCode.SKILL_NOT_FOUND));
    }

    private List<String> normalizeSkillCodes(List<String> skillCodes) {
        Map<String, String> normalizedSkillCodes = new LinkedHashMap<>();
        skillCodes.stream()
                .map(String::trim)
                .filter(skillCode -> !skillCode.isBlank())
                .forEach(skillCode -> normalizedSkillCodes.putIfAbsent(skillCode, skillCode));
        return List.copyOf(normalizedSkillCodes.values());
    }

    private Optional<SkillGovernancePolicy> resolveDefaultPolicy(String skillCode, SkillGovernancePolicy currentPolicy, boolean overwrite) {
        if (currentPolicy != null && !overwrite) {
            return Optional.empty();
        }
        SkillGovernancePolicy policy = currentPolicy == null ? new SkillGovernancePolicy() : currentPolicy;
        policy.setSkillCode(skillCode);
        applyDefaultPolicy(policy);
        return Optional.of(policy);
    }

    private void applyDefaultPolicy(SkillGovernancePolicy policy) {
        SkillGovernanceProperties.DefaultPolicy defaultPolicy = skillGovernanceProperties.getDefaultPolicy();
        policy.setEnabled(defaultPolicy.isEnabled());
        policy.setAllowedCallerIds(blankToNull(defaultPolicy.getAllowedCallerIds()));
        policy.setDailyQuota(defaultPolicy.getDailyQuota());
        policy.setFailureThreshold(defaultPolicy.getFailureThreshold());
        policy.setCircuitOpenMinutes(defaultPolicy.getCircuitOpenMinutes());
        policy.setCircuitOpenedUntil(null);
    }

    private boolean isCircuitOpen(SkillGovernancePolicy policy) {
        return policy.getCircuitOpenedUntil() != null && policy.getCircuitOpenedUntil().isAfter(LocalDateTime.now());
    }

    private boolean isCallerAllowed(SkillGovernancePolicy policy, String callerId, SkillInvokeCallerContext callerContext) {
        String allowedCallerIds = policy.getAllowedCallerIds();
        if (allowedCallerIds == null || allowedCallerIds.isBlank()) {
            return true;
        }
        List<String> identityTokens = callerContext.identityTokens(callerId);
        if (identityTokens.isEmpty()) {
            return false;
        }
        return Arrays.stream(allowedCallerIds.split("[,;\\s]+"))
                .filter(token -> !token.isBlank())
                .anyMatch(token -> identityTokens.contains(token.trim()));
    }

    private boolean isDailyQuotaExceeded(SkillGovernancePolicy policy) {
        if (policy.getDailyQuota() == null || policy.getDailyQuota() <= 0) {
            return false;
        }
        long callsToday = skillInvocationLogRepository.countBySkillCodeAndCreateTimeAfter(
                policy.getSkillCode(),
                startOfToday()
        );
        return callsToday >= policy.getDailyQuota();
    }

    private int normalizeMetricsDays(Integer days) {
        if (days == null || days <= 0) {
            return DEFAULT_METRICS_DAYS;
        }
        return Math.min(days, MAX_METRICS_DAYS);
    }

    private SkillGovernanceMetricsVO.ProtocolStat toProtocolStat(Object[] row) {
        long totalCalls = numberToLong(row[1]);
        long successCalls = numberToLong(row[2]);
        long failedCalls = numberToLong(row[3]);
        return SkillGovernanceMetricsVO.ProtocolStat.of(
                (String) row[0],
                totalCalls,
                successCalls,
                failedCalls,
                percentage(successCalls, totalCalls),
                roundTwo(row[4])
        );
    }

    private SkillGovernanceMetricsVO.SkillStat toSkillStat(Object[] row) {
        long totalCalls = numberToLong(row[1]);
        long successCalls = numberToLong(row[2]);
        long failedCalls = numberToLong(row[3]);
        return SkillGovernanceMetricsVO.SkillStat.of(
                (String) row[0],
                totalCalls,
                successCalls,
                failedCalls,
                percentage(successCalls, totalCalls),
                roundTwo(row[4]),
                (LocalDateTime) row[5]
        );
    }

    private long numberToLong(Object value) {
        return value instanceof Number number ? number.longValue() : 0L;
    }

    private double percentage(long numerator, long denominator) {
        if (denominator <= 0) {
            return 0D;
        }
        return Math.round(numerator * 10000D / denominator) / 100D;
    }

    private double roundTwo(Object value) {
        if (!(value instanceof Number number)) {
            return 0D;
        }
        return Math.round(number.doubleValue() * 100D) / 100D;
    }

    private LocalDateTime startOfToday() {
        return LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private Specification<SkillInvocationLog> buildInvocationSpecification(SkillInvocationLogSearchRequest request) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (request.getKeyword() != null && !request.getKeyword().isBlank()) {
                String keyword = "%" + request.getKeyword().trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("skillCode")), keyword),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("callerId")), keyword),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("requestId")), keyword),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("errorMessage")), keyword)
                ));
            }
            if (request.getSkillCode() != null && !request.getSkillCode().isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("skillCode"), request.getSkillCode()));
            }
            if (request.getProtocol() != null && !request.getProtocol().isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("protocol"), request.getProtocol()));
            }
            if (request.getCallerId() != null && !request.getCallerId().isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("callerId"), request.getCallerId()));
            }
            if (request.getRequestId() != null && !request.getRequestId().isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("requestId"), request.getRequestId()));
            }
            if (request.getStatus() != null && !request.getStatus().isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("status"), request.getStatus()));
            }
            if (request.getStartTime() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createTime"), request.getStartTime()));
            }
            if (request.getEndTime() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("createTime"), request.getEndTime()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
