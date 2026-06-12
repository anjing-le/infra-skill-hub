package com.anjing.model.response;

import com.anjing.entity.SkillRegistry;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SkillRegistryVO {

    private Long id;

    private String skillName;

    private String skillCode;

    private String description;

    private String protocol;

    private String endpoint;

    private String version;

    private String tags;

    private String status;

    private String visibility;

    private String inputSchema;

    private String outputSchema;

    private String protocolConfig;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    public static SkillRegistryVO from(SkillRegistry skillRegistry) {
        SkillRegistryVO vo = new SkillRegistryVO();
        vo.setId(skillRegistry.getId());
        vo.setSkillName(skillRegistry.getSkillName());
        vo.setSkillCode(skillRegistry.getSkillCode());
        vo.setDescription(skillRegistry.getDescription());
        vo.setProtocol(skillRegistry.getProtocol());
        vo.setEndpoint(skillRegistry.getEndpoint());
        vo.setVersion(skillRegistry.getVersion());
        vo.setTags(skillRegistry.getTags());
        vo.setStatus(skillRegistry.getStatus());
        vo.setVisibility(skillRegistry.getVisibility());
        vo.setInputSchema(skillRegistry.getInputSchema());
        vo.setOutputSchema(skillRegistry.getOutputSchema());
        vo.setProtocolConfig(skillRegistry.getProtocolConfig());
        vo.setCreateTime(skillRegistry.getCreateTime());
        vo.setUpdateTime(skillRegistry.getUpdateTime());
        return vo;
    }
}
