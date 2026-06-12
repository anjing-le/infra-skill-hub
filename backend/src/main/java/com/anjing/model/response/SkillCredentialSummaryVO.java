package com.anjing.model.response;

import com.anjing.config.properties.SkillCredentialProperties;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Data
public class SkillCredentialSummaryVO {

    private String credentialRef;

    private Boolean enabled;

    private String description;

    private Boolean hasAuthorization;

    private List<String> headerNames;

    public static SkillCredentialSummaryVO from(String credentialRef, SkillCredentialProperties.Credential credential) {
        SkillCredentialSummaryVO vo = new SkillCredentialSummaryVO();
        vo.setCredentialRef(credentialRef);
        vo.setEnabled(credential.isEnabled());
        vo.setDescription(credential.getDescription());
        vo.setHasAuthorization(credential.getAuthorization() != null && !credential.getAuthorization().isBlank());
        Map<String, String> headers = credential.getHeaders();
        vo.setHeaderNames(headers == null ? new ArrayList<>() : new ArrayList<>(headers.keySet()));
        return vo;
    }
}
