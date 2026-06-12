package com.anjing.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app.skill-protocol")
public class SkillProtocolProperties {

    private int connectTimeoutMs = 5000;

    private Http http = new Http();

    private Mcp mcp = new Mcp();

    @Data
    public static class Http {

        private int requestTimeoutMs = 15000;

        private int retryTimes = 0;
    }

    @Data
    public static class Mcp {

        private int requestTimeoutMs = 20000;

        private int retryTimes = 0;
    }
}
