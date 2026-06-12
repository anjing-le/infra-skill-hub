package com.anjing.skill;

import com.anjing.config.properties.SkillCredentialProperties;
import com.anjing.model.response.SkillCredentialSummaryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class SkillCredentialResolver {

    private static final String HEADER_NAME_PATTERN = "^[A-Za-z0-9][A-Za-z0-9._-]*$";

    private final SkillCredentialProperties skillCredentialProperties;

    public void applyCredentialRef(SkillProtocolOptions options, String credentialRef) {
        if (credentialRef == null || credentialRef.isBlank()) {
            return;
        }

        SkillCredentialProperties.Credential credential = skillCredentialProperties.getItems().get(credentialRef);
        if (credential == null) {
            throw new IllegalArgumentException("Skill credentialRef 未配置: " + credentialRef);
        }
        if (!credential.isEnabled()) {
            throw new IllegalArgumentException("Skill credentialRef 已停用: " + credentialRef);
        }

        options.setCredentialRef(credentialRef);
        if (credential.getAuthorization() != null && !credential.getAuthorization().isBlank()) {
            options.setAuthorization(credential.getAuthorization());
        }
        Map<String, String> credentialHeaders = credential.getHeaders();
        if (credentialHeaders == null) {
            return;
        }
        for (Map.Entry<String, String> header : credentialHeaders.entrySet()) {
            if (!isValidHeaderName(header.getKey())) {
                throw new IllegalArgumentException("Skill credentialRef 包含非法 Header 名称: " + header.getKey());
            }
            if (header.getValue() != null && !header.getValue().isBlank()) {
                options.getHeaders().put(header.getKey(), header.getValue());
            }
        }
    }

    public List<SkillCredentialSummaryVO> listSummaries() {
        return skillCredentialProperties.getItems()
                .entrySet()
                .stream()
                .map(entry -> SkillCredentialSummaryVO.from(entry.getKey(), entry.getValue()))
                .toList();
    }

    private boolean isValidHeaderName(String headerName) {
        return headerName != null && !headerName.isBlank() && headerName.matches(HEADER_NAME_PATTERN);
    }
}
