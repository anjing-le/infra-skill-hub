package com.anjing.skill;

import lombok.Data;

@Data
public class SkillDispatchResult {

    private boolean success;

    private String outputPayload;

    private String errorMessage;

    public static SkillDispatchResult success(String outputPayload) {
        SkillDispatchResult result = new SkillDispatchResult();
        result.setSuccess(true);
        result.setOutputPayload(outputPayload);
        return result;
    }

    public static SkillDispatchResult failure(String errorMessage) {
        SkillDispatchResult result = new SkillDispatchResult();
        result.setSuccess(false);
        result.setErrorMessage(errorMessage);
        return result;
    }
}
