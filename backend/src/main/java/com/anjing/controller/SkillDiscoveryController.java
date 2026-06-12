package com.anjing.controller;

import com.anjing.model.request.SkillInvokeRequest;
import com.anjing.model.request.SkillInvokeCallerContext;
import com.anjing.model.request.SkillRegistrySearchRequest;
import com.anjing.model.response.APIResponse;
import com.anjing.model.response.SkillInvocationStatsVO;
import com.anjing.model.response.SkillInvokeResponse;
import com.anjing.model.response.SkillRegistryPageVO;
import com.anjing.model.response.SkillRegistryVO;
import com.anjing.service.SkillRegistryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/skill-discovery")
public class SkillDiscoveryController {

    private final SkillRegistryService skillRegistryService;

    @GetMapping("/skills")
    public APIResponse<SkillRegistryPageVO> discover(@Valid @ModelAttribute SkillRegistrySearchRequest request) {
        return APIResponse.success(skillRegistryService.discover(request));
    }

    @GetMapping("/skills/{skillCode}")
    public APIResponse<SkillRegistryVO> detail(@PathVariable String skillCode) {
        return APIResponse.success(skillRegistryService.detailByCode(skillCode));
    }

    @PostMapping("/skills/{skillCode}/invoke")
    public APIResponse<SkillInvokeResponse> invoke(
            @PathVariable String skillCode,
            @Valid @RequestBody SkillInvokeRequest request,
            @RequestHeader(value = "X-Skill-Caller-Id", required = false) String headerCallerId,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-User-Name", required = false) String userName,
            @RequestHeader(value = "X-User-Roles", required = false) String roles
    ) {
        SkillInvokeCallerContext callerContext = SkillInvokeCallerContext.builder()
                .headerCallerId(headerCallerId)
                .userId(userId)
                .userName(userName)
                .roles(roles)
                .build();
        return APIResponse.success(skillRegistryService.invoke(skillCode, request, callerContext), "调用 Skill 成功");
    }

    @GetMapping("/skills/{skillCode}/stats")
    public APIResponse<SkillInvocationStatsVO> stats(@PathVariable String skillCode) {
        return APIResponse.success(skillRegistryService.stats(skillCode));
    }
}
