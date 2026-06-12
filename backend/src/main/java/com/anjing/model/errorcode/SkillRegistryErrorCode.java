package com.anjing.model.errorcode;

public enum SkillRegistryErrorCode implements ErrorCode {

    SKILL_NOT_FOUND("2200", "Skill 不存在"),
    SKILL_CODE_DUPLICATED("2201", "Skill 编码已存在"),
    SKILL_NOT_PUBLISHED("2202", "Skill 未发布，不能被发现或调用"),
    SKILL_INVOKE_FAILED("2203", "Skill 调用失败"),
    SKILL_GOVERNANCE_REJECTED("2204", "Skill 调用被治理策略拒绝"),
    SKILL_INVOCATION_LOG_NOT_FOUND("2205", "Skill 调用日志不存在");

    private final String code;
    private final String message;

    SkillRegistryErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
