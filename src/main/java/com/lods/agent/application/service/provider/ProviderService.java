package com.lods.agent.application.service.provider;

import com.lods.agent.application.model.provider.CreateUserProviderConfigCommand;
import com.lods.agent.application.model.provider.DeleteUserProviderCommand;
import com.lods.agent.application.model.provider.ProviderAvailabilityQuery;
import com.lods.agent.application.model.provider.ProviderCredential;
import com.lods.agent.application.model.provider.ProviderKeyResolveCommand;
import com.lods.agent.application.model.provider.ProviderResult;
import com.lods.agent.application.model.provider.ProviderWriteCommand;
import com.lods.agent.application.model.provider.ResolvedProviderResult;
import com.lods.agent.application.model.provider.UpdateGlobalProviderConfigCommand;
import com.lods.agent.application.model.provider.UpdateUserProviderConfigCommand;

import com.lods.agent.application.assembler.ProviderAssembler;
import com.lods.agent.application.port.ProviderSecurityPort;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.domain.model.provider.AgentModelProvider;
import com.lods.agent.domain.model.provider.CreateGlobalProviderCommand;
import com.lods.agent.domain.model.provider.CreateUserProviderCommand;
import com.lods.agent.domain.model.provider.ProviderScope;
import com.lods.agent.domain.service.provider.ModelProviderDomainService;
import com.lods.agent.domain.model.provider.ProviderConfiguration;
import com.lods.agent.domain.model.provider.ProviderOwnershipQuery;
import com.lods.agent.domain.model.provider.ResolveProviderQuery;
import com.lods.agent.domain.model.provider.StoreProviderKeyCommand;
import com.lods.agent.domain.model.provider.UpdateGlobalProviderCommand;
import com.lods.agent.domain.model.provider.UpdateUserProviderCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 全局及用户模型供应商配置、密钥解析和引用保护。
 * 核心跳转：Provider/Session Controller -> {@link ProviderService} -> {@link ModelProviderDomainService}。
 */
@Service
@RequiredArgsConstructor
public class ProviderService {

    private final ModelProviderDomainService domainService;
    private final ProviderAssembler assembler;
    private final ProviderSecurityPort securityPort;
    private final Clock clock;

    public List<ProviderResult> listAvailable(Long userId) {
        return assembler.toResults(domainService.listAvailable(userId));
    }

    public List<ProviderResult> listGlobal() {
        return assembler.toResults(domainService.listGlobal());
    }

    public ResolvedProviderResult resolveProvider(ProviderAvailabilityQuery query) {
        AgentModelProvider provider = domainService.resolveProvider(
                new ResolveProviderQuery(query.getProviderId(), query.getUserId()));
        return assembler.toResolved(provider);
    }

    @Transactional
    public ProviderResult createGlobal(ProviderWriteCommand command) {
        if (command.getProviderCredential() != null) {
            throw new AgentException(AgentErrorCode.PROVIDER_KEY_TWO_STEP_REQUIRED);
        }
        return assembler.toResult(domainService.createGlobal(new CreateGlobalProviderCommand(
                normalizedConfiguration(command), LocalDateTime.now(clock))));
    }

    @Transactional
    public ProviderResult updateGlobal(UpdateGlobalProviderConfigCommand command) {
        LocalDateTime now = LocalDateTime.now(clock);
        AgentModelProvider provider = domainService.updateGlobal(new UpdateGlobalProviderCommand(
                command.getProviderId(), normalizedConfiguration(command.getProvider()), now));
        ProviderCredential credential = command.getProvider().getProviderCredential();
        if (credential != null) {
            String plainKey = securityPort.decryptUserKey(
                    credential, command.getProviderId(), command.getIdempotencyKey());
            provider = domainService.storeKey(new StoreProviderKeyCommand(
                    command.getProviderId(),
                    securityPort.encryptStoredKey(command.getProviderId(), plainKey),
                    securityPort.hint(plainKey),
                    now));
        }
        return assembler.toResult(provider);
    }

    @Transactional
    public void deleteGlobal(Long providerId) {
        domainService.deleteGlobal(providerId);
    }

    @Transactional
    public ProviderResult createUser(CreateUserProviderConfigCommand command) {
        if (command.getProvider().getProviderCredential() != null) {
            throw new AgentException(AgentErrorCode.PROVIDER_KEY_NOT_ACCEPTED);
        }
        return assembler.toResult(domainService.createUser(new CreateUserProviderCommand(
                command.getUserId(),
                normalizedConfiguration(command.getProvider()),
                LocalDateTime.now(clock))));
    }

    @Transactional
    public ProviderResult updateUser(UpdateUserProviderConfigCommand command) {
        if (command.getProvider().getProviderCredential() != null) {
            throw new AgentException(AgentErrorCode.PROVIDER_KEY_NOT_ACCEPTED);
        }
        return assembler.toResult(domainService.updateUser(new UpdateUserProviderCommand(
                command.getUserId(),
                command.getProviderId(),
                normalizedConfiguration(command.getProvider()),
                LocalDateTime.now(clock))));
    }

    @Transactional
    public void deleteUser(DeleteUserProviderCommand command) {
        domainService.deleteUser(new ProviderOwnershipQuery(
                command.getUserId(), command.getProviderId()));
    }

    public String resolveApiKey(ProviderKeyResolveCommand command) {
        AgentModelProvider provider = domainService.resolveProvider(
                new ResolveProviderQuery(command.getProviderId(), command.getUserId()));
        if (provider.getScope() == ProviderScope.GLOBAL) {
            return securityPort.decryptStoredKey(provider.getId(), provider.getApiKeyCiphertext());
        }
        return securityPort.decryptUserKey(
                command.getProviderCredential(), provider.getId(), command.getRequestScopeKey());
    }

    private ProviderConfiguration normalizedConfiguration(ProviderWriteCommand command) {
        ProviderConfiguration configuration = assembler.toConfiguration(command);
        configuration.setBaseUrl(securityPort.normalizeEndpoint(configuration.getBaseUrl()));
        return configuration;
    }

}
