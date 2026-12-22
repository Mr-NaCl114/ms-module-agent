package com.lods.agent.interfaces.model.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.Accessors;

@Getter
@AllArgsConstructor
@Accessors(fluent = true)
public class GatewayPrincipal {
    private final Long userId;
    private final String subjectType;
    private final String roleCode;
    private final Integer permissionVersion;
    private final String requestId;
}
