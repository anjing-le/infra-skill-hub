package com.anjing.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SkillInvokeRequest {

    @Size(max = 80, message = "调用方标识不能超过80个字符")
    private String callerId;

    @Size(max = 80, message = "请求标识不能超过80个字符")
    private String requestId;

    @NotBlank(message = "调用入参不能为空")
    @Size(max = 65535, message = "调用入参不能超过65535个字符")
    private String inputPayload;

    @Size(max = 65535, message = "调用元数据不能超过65535个字符")
    private String metadata;
}
