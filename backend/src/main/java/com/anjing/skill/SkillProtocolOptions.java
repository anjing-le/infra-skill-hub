package com.anjing.skill;

import lombok.Data;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

@Data
public class SkillProtocolOptions {

    private int requestTimeoutMs;

    private int retryTimes;

    private String credentialRef;

    private String authorization;

    private Map<String, String> headers = new LinkedHashMap<>();

    public Duration requestTimeout() {
        return Duration.ofMillis(requestTimeoutMs);
    }
}
