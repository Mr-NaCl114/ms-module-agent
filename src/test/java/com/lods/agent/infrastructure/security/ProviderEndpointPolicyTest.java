package com.lods.agent.infrastructure.security;

import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.infrastructure.config.AgentProperties;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProviderEndpointPolicyTest {

    @Test
    void normalizesAllowedHttpsEndpoint() {
        AgentProperties properties = new AgentProperties();
        properties.getProvider().setAllowedHosts(List.of("api.openai.com"));
        properties.getProvider().setEnforcePrivateIpBlock(false);
        ProviderEndpointPolicy policy = new ProviderEndpointPolicy(properties);

        assertThat(policy.validateAndNormalize("https://api.openai.com/v1/"))
                .isEqualTo("https://api.openai.com/v1");
    }

    @Test
    void rejectsUnknownHostAndNonV1Path() {
        AgentProperties properties = new AgentProperties();
        properties.getProvider().setAllowedHosts(List.of("api.openai.com"));
        properties.getProvider().setEnforcePrivateIpBlock(false);
        ProviderEndpointPolicy policy = new ProviderEndpointPolicy(properties);

        assertThatThrownBy(() -> policy.validateAndNormalize("https://example.com/v1"))
                .isInstanceOfSatisfying(AgentException.class, ex ->
                        assertThat(ex.getErrorCode()).isEqualTo(AgentErrorCode.PROVIDER_HOST_NOT_ALLOWED));
        assertThatThrownBy(() -> policy.validateAndNormalize("https://api.openai.com/chat"))
                .isInstanceOfSatisfying(AgentException.class, ex ->
                        assertThat(ex.getErrorCode()).isEqualTo(AgentErrorCode.PROVIDER_URL_INVALID));
    }
}
