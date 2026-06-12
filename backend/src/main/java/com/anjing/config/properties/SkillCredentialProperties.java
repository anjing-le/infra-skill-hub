package com.anjing.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
@Component
@ConfigurationProperties(prefix = "app.skill-credentials")
public class SkillCredentialProperties {

    private Map<String, Credential> items = new LinkedHashMap<>();

    @Data
    public static class Credential {

        private boolean enabled = true;

        private String description;

        private String authorization;

        private Map<String, String> headers = new LinkedHashMap<>();
    }
}
