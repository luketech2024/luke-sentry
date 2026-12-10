package com.luke.sentry.server.arthas.web;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 *
 * @since 2025/9/25 19:34
 */
@Data
public class AgentDTO {

    @NotBlank(message = "agentId不能为空")
    private String agentId;
}
