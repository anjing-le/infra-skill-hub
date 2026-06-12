package com.anjing.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class SkillGovernancePolicyBatchRequest {

    @NotEmpty(message = "Skill 编码不能为空")
    @Size(max = 200, message = "单次最多批量处理200个 Skill")
    private List<@NotBlank(message = "Skill 编码不能为空") @Size(max = 80, message = "Skill 编码不能超过80个字符") String> skillCodes;

    @NotNull(message = "启停状态不能为空")
    private Boolean enabled;
}
