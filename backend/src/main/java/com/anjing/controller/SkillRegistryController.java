package com.anjing.controller;

import com.anjing.model.request.SkillRegistryRequest;
import com.anjing.model.request.SkillRegistrySearchRequest;
import com.anjing.model.response.APIResponse;
import com.anjing.model.response.SkillRegistryPageVO;
import com.anjing.model.response.SkillRegistryVO;
import com.anjing.service.SkillRegistryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/skills")
public class SkillRegistryController {

    private final SkillRegistryService skillRegistryService;

    @GetMapping
    public APIResponse<SkillRegistryPageVO> list(@Valid @ModelAttribute SkillRegistrySearchRequest request) {
        return APIResponse.success(skillRegistryService.list(request));
    }

    @GetMapping("/{id}")
    public APIResponse<SkillRegistryVO> detail(@PathVariable Long id) {
        return APIResponse.success(skillRegistryService.detail(id));
    }

    @PostMapping
    public APIResponse<SkillRegistryVO> create(@Valid @RequestBody SkillRegistryRequest request) {
        return APIResponse.success(skillRegistryService.create(request), "创建 Skill 成功");
    }

    @PutMapping("/{id}")
    public APIResponse<SkillRegistryVO> update(@PathVariable Long id, @Valid @RequestBody SkillRegistryRequest request) {
        return APIResponse.success(skillRegistryService.update(id, request), "更新 Skill 成功");
    }

    @DeleteMapping("/{id}")
    public APIResponse<Void> delete(@PathVariable Long id) {
        skillRegistryService.delete(id);
        return APIResponse.success("删除 Skill 成功");
    }
}
