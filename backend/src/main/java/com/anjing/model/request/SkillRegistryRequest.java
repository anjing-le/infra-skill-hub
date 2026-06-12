package com.anjing.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SkillRegistryRequest {

    @NotBlank(message = "Skill 名称不能为空")
    @Size(max = 80, message = "Skill 名称不能超过80个字符")
    private String skillName;

    @NotBlank(message = "Skill 编码不能为空")
    @Size(max = 80, message = "Skill 编码不能超过80个字符")
    @Pattern(regexp = "^[a-z][a-z0-9_\\-]*$", message = "Skill 编码只能使用小写字母、数字、下划线和短横线，且必须以小写字母开头")
    private String skillCode;

    @Size(max = 500, message = "Skill 描述不能超过500个字符")
    private String description;

    @NotBlank(message = "协议不能为空")
    @Pattern(regexp = "HTTP|MCP|INTERNAL", message = "协议只支持HTTP、MCP或INTERNAL")
    private String protocol;

    @NotBlank(message = "入口地址不能为空")
    @Size(max = 500, message = "入口地址不能超过500个字符")
    private String endpoint;

    @NotBlank(message = "版本不能为空")
    @Size(max = 40, message = "版本不能超过40个字符")
    private String version;

    @Size(max = 300, message = "标签不能超过300个字符")
    private String tags;

    @NotBlank(message = "状态不能为空")
    @Pattern(regexp = "DRAFT|PUBLISHED|DISABLED", message = "状态只支持DRAFT、PUBLISHED或DISABLED")
    private String status;

    @NotBlank(message = "可见范围不能为空")
    @Pattern(regexp = "PUBLIC|PRIVATE|INTERNAL", message = "可见范围只支持PUBLIC、PRIVATE或INTERNAL")
    private String visibility;

    private String inputSchema;

    private String outputSchema;

    @Size(max = 65535, message = "协议配置不能超过65535个字符")
    private String protocolConfig;
}
