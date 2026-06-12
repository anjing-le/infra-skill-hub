package com.anjing.controller;

import com.anjing.model.request.SkillGovernancePolicyRequest;
import com.anjing.model.request.SkillGovernancePolicyApplyDefaultRequest;
import com.anjing.model.request.SkillGovernancePolicyBatchRequest;
import com.anjing.model.request.SkillInvocationLogSearchRequest;
import com.anjing.model.response.APIResponse;
import com.anjing.model.response.SkillCredentialSummaryVO;
import com.anjing.model.response.SkillGovernanceMetricsVO;
import com.anjing.model.response.SkillGovernancePolicyVO;
import com.anjing.model.response.SkillGovernancePolicyTemplateVO;
import com.anjing.model.response.SkillInvocationLogPageVO;
import com.anjing.model.response.SkillInvocationLogVO;
import com.anjing.skill.governance.SkillGovernanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/skill-governance")
public class SkillGovernanceController {

    private final SkillGovernanceService skillGovernanceService;

    @GetMapping("/policies/default-template")
    public APIResponse<SkillGovernancePolicyTemplateVO> defaultPolicyTemplate() {
        return APIResponse.success(skillGovernanceService.defaultPolicyTemplate());
    }

    @GetMapping("/policies")
    public APIResponse<List<SkillGovernancePolicyVO>> listPolicies() {
        return APIResponse.success(skillGovernanceService.listPolicies());
    }

    @GetMapping("/policies/{skillCode}")
    public APIResponse<SkillGovernancePolicyVO> detail(@PathVariable String skillCode) {
        return APIResponse.success(skillGovernanceService.detail(skillCode));
    }

    @PutMapping("/policies/{skillCode}")
    public APIResponse<SkillGovernancePolicyVO> save(@PathVariable String skillCode, @Valid @RequestBody SkillGovernancePolicyRequest request) {
        return APIResponse.success(skillGovernanceService.save(skillCode, request), "保存 Skill 治理策略成功");
    }

    @PutMapping("/policies/batch/enabled")
    public APIResponse<List<SkillGovernancePolicyVO>> batchUpdateEnabled(@Valid @RequestBody SkillGovernancePolicyBatchRequest request) {
        return APIResponse.success(skillGovernanceService.batchUpdateEnabled(request), "批量更新 Skill 治理策略成功");
    }

    @PutMapping("/policies/batch/default-template")
    public APIResponse<List<SkillGovernancePolicyVO>> batchApplyDefaultPolicy(@Valid @RequestBody SkillGovernancePolicyApplyDefaultRequest request) {
        return APIResponse.success(skillGovernanceService.batchApplyDefaultPolicy(request), "批量应用默认治理策略成功");
    }

    @GetMapping("/credentials")
    public APIResponse<List<SkillCredentialSummaryVO>> credentials() {
        return APIResponse.success(skillGovernanceService.credentials());
    }

    @GetMapping("/metrics")
    public APIResponse<SkillGovernanceMetricsVO> metrics(@RequestParam(defaultValue = "7") Integer days) {
        return APIResponse.success(skillGovernanceService.metrics(days));
    }

    @GetMapping("/invocations")
    public APIResponse<SkillInvocationLogPageVO> invocations(@Valid @ModelAttribute SkillInvocationLogSearchRequest request) {
        return APIResponse.success(skillGovernanceService.listInvocations(request));
    }

    @GetMapping("/invocations/{id}")
    public APIResponse<SkillInvocationLogVO> invocationDetail(@PathVariable Long id) {
        return APIResponse.success(skillGovernanceService.invocationDetail(id));
    }
}
