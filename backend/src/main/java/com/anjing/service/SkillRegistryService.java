package com.anjing.service;

import com.anjing.entity.SkillRegistry;
import com.anjing.entity.SkillInvocationLog;
import com.anjing.model.errorcode.SkillRegistryErrorCode;
import com.anjing.model.exception.BizException;
import com.anjing.model.request.SkillInvokeCallerContext;
import com.anjing.model.request.SkillInvokeRequest;
import com.anjing.model.request.SkillRegistryRequest;
import com.anjing.model.request.SkillRegistrySearchRequest;
import com.anjing.model.response.SkillInvocationStatsVO;
import com.anjing.model.response.SkillInvokeResponse;
import com.anjing.model.response.SkillRegistryPageVO;
import com.anjing.model.response.SkillRegistryVO;
import com.anjing.repository.SkillInvocationLogRepository;
import com.anjing.repository.SkillRegistryRepository;
import com.anjing.skill.SkillDispatchResult;
import com.anjing.skill.SkillProtocolDispatcher;
import com.anjing.skill.governance.SkillGovernanceDecision;
import com.anjing.skill.governance.SkillGovernanceService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SkillRegistryService {

    private static final String STATUS_PUBLISHED = "PUBLISHED";
    private static final String INVOKE_SUCCESS = "SUCCESS";
    private static final String INVOKE_FAILED = "FAILED";

    private final SkillRegistryRepository skillRegistryRepository;
    private final SkillInvocationLogRepository skillInvocationLogRepository;
    private final SkillProtocolDispatcher skillProtocolDispatcher;
    private final SkillGovernanceService skillGovernanceService;

    @Transactional(readOnly = true)
    public SkillRegistryPageVO list(SkillRegistrySearchRequest request) {
        PageRequest pageRequest = PageRequest.of(
                request.getCurrent() - 1,
                request.getSize(),
                Sort.by(Sort.Order.desc("updateTime"), Sort.Order.desc("id"))
        );
        Page<SkillRegistry> page = skillRegistryRepository.findAll(buildSpecification(request), pageRequest);
        List<SkillRegistryVO> records = page.getContent().stream().map(SkillRegistryVO::from).toList();
        return SkillRegistryPageVO.of(records, request.getCurrent(), request.getSize(), page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public SkillRegistryVO detail(Long id) {
        return SkillRegistryVO.from(findById(id));
    }

    @Transactional(readOnly = true)
    public SkillRegistryPageVO discover(SkillRegistrySearchRequest request) {
        if (request.getStatus() == null || request.getStatus().isBlank()) {
            request.setStatus(STATUS_PUBLISHED);
        }
        return list(request);
    }

    @Transactional(readOnly = true)
    public SkillRegistryVO detailByCode(String skillCode) {
        SkillRegistry skillRegistry = findPublishedByCode(skillCode);
        return SkillRegistryVO.from(skillRegistry);
    }

    @Transactional(noRollbackFor = BizException.class)
    public SkillInvokeResponse invoke(String skillCode, SkillInvokeRequest request) {
        return invoke(skillCode, request, SkillInvokeCallerContext.empty());
    }

    @Transactional(noRollbackFor = BizException.class)
    public SkillInvokeResponse invoke(String skillCode, SkillInvokeRequest request, SkillInvokeCallerContext callerContext) {
        long startTime = System.currentTimeMillis();
        SkillRegistry skillRegistry = findPublishedByCode(skillCode);
        request.setCallerId(resolveCallerId(request, callerContext));
        SkillInvocationLog invocationLog = new SkillInvocationLog();
        invocationLog.setSkillId(skillRegistry.getId());
        invocationLog.setSkillCode(skillRegistry.getSkillCode());
        invocationLog.setProtocol(skillRegistry.getProtocol());
        invocationLog.setCallerId(request.getCallerId());
        invocationLog.setRequestId(request.getRequestId());
        invocationLog.setInputPayload(request.getInputPayload());
        invocationLog.setMetadata(request.getMetadata());

        SkillGovernanceDecision governanceDecision = skillGovernanceService.inspectBeforeInvoke(skillRegistry, request, callerContext);
        if (!governanceDecision.isAllowed()) {
            invocationLog.setStatus(INVOKE_FAILED);
            invocationLog.setErrorMessage(governanceDecision.getReason());
            invocationLog.setDurationMs(System.currentTimeMillis() - startTime);
            SkillInvocationLog saved = skillInvocationLogRepository.save(invocationLog);
            log.warn("Skill 调用被治理策略拒绝: invocationId={}, skillCode={}, reason={}", saved.getId(), saved.getSkillCode(), governanceDecision.getReason());
            throw new BizException(governanceDecision.getReason(), SkillRegistryErrorCode.SKILL_GOVERNANCE_REJECTED);
        }

        SkillDispatchResult dispatchResult;
        try {
            dispatchResult = skillProtocolDispatcher.dispatch(skillRegistry, request);
        } catch (RuntimeException e) {
            invocationLog.setStatus(INVOKE_FAILED);
            invocationLog.setErrorMessage(e.getMessage());
            invocationLog.setDurationMs(System.currentTimeMillis() - startTime);
            SkillInvocationLog saved = skillInvocationLogRepository.save(invocationLog);
            skillGovernanceService.recordFailure(skillRegistry.getSkillCode());
            log.warn("Skill 调用异常: invocationId={}, skillCode={}, error={}", saved.getId(), saved.getSkillCode(), e.getMessage());
            throw new BizException(e.getMessage(), e, SkillRegistryErrorCode.SKILL_INVOKE_FAILED);
        }

        invocationLog.setOutputPayload(dispatchResult.getOutputPayload());
        invocationLog.setStatus(dispatchResult.isSuccess() ? INVOKE_SUCCESS : INVOKE_FAILED);
        invocationLog.setErrorMessage(dispatchResult.getErrorMessage());
        invocationLog.setDurationMs(System.currentTimeMillis() - startTime);
        SkillInvocationLog saved = skillInvocationLogRepository.save(invocationLog);
        if (!dispatchResult.isSuccess()) {
            skillGovernanceService.recordFailure(skillRegistry.getSkillCode());
            log.warn("Skill 调用失败: invocationId={}, skillCode={}, error={}", saved.getId(), saved.getSkillCode(), dispatchResult.getErrorMessage());
            throw new BizException(dispatchResult.getErrorMessage(), SkillRegistryErrorCode.SKILL_INVOKE_FAILED);
        }
        skillGovernanceService.recordSuccess(skillRegistry.getSkillCode());
        log.info("Skill 调用成功: invocationId={}, skillCode={}", saved.getId(), saved.getSkillCode());
        return SkillInvokeResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public SkillInvocationStatsVO stats(String skillCode) {
        findBySkillCode(skillCode);
        long totalCalls = skillInvocationLogRepository.countBySkillCode(skillCode);
        long successCalls = skillInvocationLogRepository.countBySkillCodeAndStatus(skillCode, INVOKE_SUCCESS);
        long failedCalls = skillInvocationLogRepository.countBySkillCodeAndStatus(skillCode, INVOKE_FAILED);
        return SkillInvocationStatsVO.of(
                skillCode,
                totalCalls,
                successCalls,
                failedCalls,
                skillInvocationLogRepository.findFirstBySkillCodeOrderByCreateTimeDesc(skillCode)
                        .map(SkillInvocationLog::getCreateTime)
                        .orElse(null)
        );
    }

    @Transactional
    public SkillRegistryVO create(SkillRegistryRequest request) {
        if (skillRegistryRepository.existsBySkillCode(request.getSkillCode())) {
            throw new BizException(SkillRegistryErrorCode.SKILL_CODE_DUPLICATED);
        }

        SkillRegistry skillRegistry = new SkillRegistry();
        applyRequest(skillRegistry, request);
        SkillRegistry saved = skillRegistryRepository.save(skillRegistry);
        log.info("创建 Skill 成功: id={}, skillCode={}", saved.getId(), saved.getSkillCode());
        return SkillRegistryVO.from(saved);
    }

    @Transactional
    public SkillRegistryVO update(Long id, SkillRegistryRequest request) {
        SkillRegistry skillRegistry = findById(id);
        if (skillRegistryRepository.existsBySkillCodeAndIdNot(request.getSkillCode(), id)) {
            throw new BizException(SkillRegistryErrorCode.SKILL_CODE_DUPLICATED);
        }

        applyRequest(skillRegistry, request);
        SkillRegistry saved = skillRegistryRepository.save(skillRegistry);
        log.info("更新 Skill 成功: id={}, skillCode={}", saved.getId(), saved.getSkillCode());
        return SkillRegistryVO.from(saved);
    }

    @Transactional
    public void delete(Long id) {
        SkillRegistry skillRegistry = findById(id);
        skillRegistryRepository.delete(skillRegistry);
        log.info("删除 Skill 成功: id={}, skillCode={}", id, skillRegistry.getSkillCode());
    }

    private SkillRegistry findById(Long id) {
        return skillRegistryRepository.findById(id)
                .orElseThrow(() -> new BizException(SkillRegistryErrorCode.SKILL_NOT_FOUND));
    }

    private SkillRegistry findBySkillCode(String skillCode) {
        return skillRegistryRepository.findBySkillCode(skillCode)
                .orElseThrow(() -> new BizException(SkillRegistryErrorCode.SKILL_NOT_FOUND));
    }

    private SkillRegistry findPublishedByCode(String skillCode) {
        SkillRegistry skillRegistry = findBySkillCode(skillCode);
        if (!STATUS_PUBLISHED.equals(skillRegistry.getStatus())) {
            throw new BizException(SkillRegistryErrorCode.SKILL_NOT_PUBLISHED);
        }
        return skillRegistry;
    }

    private void applyRequest(SkillRegistry skillRegistry, SkillRegistryRequest request) {
        skillRegistry.setSkillName(request.getSkillName());
        skillRegistry.setSkillCode(request.getSkillCode());
        skillRegistry.setDescription(request.getDescription());
        skillRegistry.setProtocol(request.getProtocol());
        skillRegistry.setEndpoint(request.getEndpoint());
        skillRegistry.setVersion(request.getVersion());
        skillRegistry.setTags(request.getTags());
        skillRegistry.setStatus(request.getStatus());
        skillRegistry.setVisibility(request.getVisibility());
        skillRegistry.setInputSchema(request.getInputSchema());
        skillRegistry.setOutputSchema(request.getOutputSchema());
        skillRegistry.setProtocolConfig(request.getProtocolConfig());
    }

    private String resolveCallerId(SkillInvokeRequest request, SkillInvokeCallerContext callerContext) {
        String callerId = firstNonBlank(
                request.getCallerId(),
                callerContext.getHeaderCallerId(),
                prefixedUserId(callerContext.getUserId()),
                callerContext.getUserName()
        );
        if (callerId != null && callerId.length() > 80) {
            throw new BizException("调用方标识不能超过80个字符", SkillRegistryErrorCode.SKILL_GOVERNANCE_REJECTED);
        }
        return callerId;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }

    private String prefixedUserId(String userId) {
        return userId == null || userId.isBlank() ? null : "user:" + userId.trim();
    }

    private Specification<SkillRegistry> buildSpecification(SkillRegistrySearchRequest request) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (request.getKeyword() != null && !request.getKeyword().isBlank()) {
                String keyword = "%" + request.getKeyword().trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("skillName")), keyword),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("skillCode")), keyword),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), keyword)
                ));
            }
            if (request.getProtocol() != null && !request.getProtocol().isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("protocol"), request.getProtocol()));
            }
            if (request.getStatus() != null && !request.getStatus().isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("status"), request.getStatus()));
            }
            if (request.getVisibility() != null && !request.getVisibility().isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("visibility"), request.getVisibility()));
            }
            if (request.getTag() != null && !request.getTag().isBlank()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("tags")), "%" + request.getTag().trim().toLowerCase() + "%"));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
