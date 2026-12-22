package com.lods.agent.domain.service.provider;

import com.lods.agent.domain.model.provider.CreateGlobalProviderCommand;
import com.lods.agent.domain.model.provider.CreateUserProviderCommand;
import com.lods.agent.domain.model.provider.ProviderAvailabilityQuery;
import com.lods.agent.domain.model.provider.ProviderConfiguration;
import com.lods.agent.domain.model.provider.ProviderOwnershipQuery;
import com.lods.agent.domain.model.provider.ResolveProviderQuery;
import com.lods.agent.domain.model.provider.SaveAgentProviderCommand;
import com.lods.agent.domain.model.provider.StoreProviderKeyCommand;
import com.lods.agent.domain.model.provider.UpdateGlobalProviderCommand;
import com.lods.agent.domain.model.provider.UpdateUserProviderCommand;

import com.lods.agent.domain.assembler.AgentPersistenceAssembler;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.domain.model.provider.AgentModelProvider;
import com.lods.agent.domain.model.provider.ProviderScope;
import com.lods.agent.infrastructure.model.provider.AvailableProviderQuery;
import com.lods.agent.infrastructure.model.provider.PersistAgentProviderCommand;
import com.lods.agent.infrastructure.repo.AgentProviderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 模型供应商配置持久化和可用范围查询。
 * 核心跳转：{@link com.lods.agent.application.service.provider.ProviderService} -> {@link ModelProviderDomainService} -> Mapper。
 */
@Service
@RequiredArgsConstructor
public class ModelProviderDomainService {
    private static final String GLOBAL_DEFAULT = "DEFAULT";
    private final AgentProviderRepository repository;
    private final AgentPersistenceAssembler assembler;

    public AgentModelProvider resolveProvider(ResolveProviderQuery query) {
        AgentModelProvider provider = query.getProviderId() == null
                ? findGlobalDefault()
                : findAvailable(new ProviderAvailabilityQuery(query.getProviderId(), query.getUserId()));
        if (provider == null || !Boolean.TRUE.equals(provider.getEnabled())) {
            throw new AgentException(AgentErrorCode.PROVIDER_NOT_AVAILABLE);
        }
        return provider;
    }

    public AgentModelProvider createGlobal(CreateGlobalProviderCommand command) {
        if (findGlobalDefault() != null) {
            throw new AgentException(AgentErrorCode.GLOBAL_PROVIDER_EXISTS);
        }
        return saveNew(command.getConfiguration(), ProviderScope.GLOBAL, null,
                GLOBAL_DEFAULT, command.getNow());
    }

    public AgentModelProvider createUser(CreateUserProviderCommand command) {
        return saveNew(command.getConfiguration(), ProviderScope.USER, command.getUserId(),
                null, command.getNow());
    }

    public AgentModelProvider updateGlobal(UpdateGlobalProviderCommand command) {
        AgentModelProvider provider = requireGlobal(command.getProviderId());
        applyConfiguration(provider, command.getConfiguration());
        touch(provider, command.getNow());
        save(new SaveAgentProviderCommand(provider));
        return provider;
    }

    public AgentModelProvider updateUser(UpdateUserProviderCommand command) {
        AgentModelProvider provider = requireOwned(new ProviderOwnershipQuery(
                command.getUserId(), command.getProviderId()));
        applyConfiguration(provider, command.getConfiguration());
        touch(provider, command.getNow());
        save(new SaveAgentProviderCommand(provider));
        return provider;
    }

    public AgentModelProvider requireGlobal(Long providerId) {
        AgentModelProvider provider = findById(providerId);
        if (provider == null || provider.getScope() != ProviderScope.GLOBAL
                || !GLOBAL_DEFAULT.equals(provider.getDefaultKey())) {
            throw new AgentException(AgentErrorCode.PROVIDER_NOT_FOUND);
        }
        return provider;
    }

    public AgentModelProvider requireOwned(ProviderOwnershipQuery query) {
        AgentModelProvider provider = findById(query.getProviderId());
        if (provider == null || provider.getScope() != ProviderScope.USER
                || !query.getUserId().equals(provider.getOwnerUserId())) {
            throw new AgentException(AgentErrorCode.PROVIDER_NOT_FOUND);
        }
        return provider;
    }

    public List<AgentModelProvider> listGlobal() {
        return listAll().stream()
                .filter(provider -> provider.getScope() == ProviderScope.GLOBAL
                        && GLOBAL_DEFAULT.equals(provider.getDefaultKey()))
                .toList();
    }

    public AgentModelProvider storeKey(StoreProviderKeyCommand command) {
        AgentModelProvider provider = requireGlobal(command.getProviderId());
        provider.setApiKeyCiphertext(command.getCiphertext());
        provider.setApiKeyHint(command.getHint());
        touch(provider, command.getNow());
        save(new SaveAgentProviderCommand(provider));
        return provider;
    }

    public AgentModelProvider findById(Long id) {
        return assembler.toModel(repository.findById(id));
    }

    public AgentModelProvider findGlobalDefault() {
        return assembler.toModel(repository.findGlobalDefault());
    }

    public List<AgentModelProvider> listAvailable(Long userId) {
        return repository.listAvailable(userId).stream().map(assembler::toModel).toList();
    }

    public List<AgentModelProvider> listAll() {
        return repository.listAll().stream().map(assembler::toModel).toList();
    }

    public AgentModelProvider findAvailable(ProviderAvailabilityQuery query) {
        return assembler.toModel(repository.findAvailable(
                new AvailableProviderQuery(
                        query.getProviderId(), query.getUserId())));
    }

    public void save(SaveAgentProviderCommand command) {
        repository.save(new PersistAgentProviderCommand(
                assembler.toRow(command.getProvider())));
    }

    public void delete(Long id) {
        repository.delete(id);
    }

    public void deleteGlobal(Long providerId) {
        delete(requireGlobal(providerId).getId());
    }

    public void deleteUser(ProviderOwnershipQuery query) {
        delete(requireOwned(query).getId());
    }

    private AgentModelProvider saveNew(ProviderConfiguration configuration,
                                       ProviderScope scope,
                                       Long ownerUserId,
                                       String defaultKey,
                                       java.time.LocalDateTime now) {
        AgentModelProvider provider = new AgentModelProvider();
        applyConfiguration(provider, configuration);
        provider.setScope(scope);
        provider.setOwnerUserId(ownerUserId);
        provider.setDefaultKey(defaultKey);
        provider.setVersion(0);
        provider.setCreatedAt(now);
        provider.setUpdatedAt(now);
        save(new SaveAgentProviderCommand(provider));
        return provider;
    }

    private void applyConfiguration(AgentModelProvider provider, ProviderConfiguration configuration) {
        if (configuration.getMaxOutputTokens() >= configuration.getContextWindow()) {
            throw new AgentException(AgentErrorCode.PROVIDER_BUDGET_INVALID);
        }
        provider.setName(configuration.getName());
        provider.setBaseUrl(configuration.getBaseUrl());
        provider.setModel(configuration.getModel());
        provider.setContextWindow(configuration.getContextWindow());
        provider.setMaxOutputTokens(configuration.getMaxOutputTokens());
        provider.setReasoningEffort(configuration.getReasoningEffort());
        provider.setEnabled(configuration.getEnabled());
    }

    private void touch(AgentModelProvider provider, java.time.LocalDateTime now) {
        provider.setUpdatedAt(now);
        provider.setVersion(provider.getVersion() + 1);
    }
}
