package com.lods.agent.infrastructure.repo;

import com.lods.agent.infrastructure.model.provider.AvailableProviderQuery;
import com.lods.agent.infrastructure.model.provider.PersistAgentProviderCommand;

import com.lods.agent.infrastructure.repo.mapper.AgentModelProviderMapper;
import com.lods.agent.infrastructure.model.provider.AgentModelProviderRow;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Agent 模型供应商数据库仓储。
 * 核心跳转：ModelProviderDomainService -> AgentProviderRepository -> Mapper。
 */
@Repository
@RequiredArgsConstructor
public class AgentProviderRepository {
    private final AgentModelProviderMapper mapper;

    public AgentModelProviderRow findById(Long id) {
        return mapper.selectById(id);
    }

    public AgentModelProviderRow findGlobalDefault() {
        return mapper.selectGlobalDefault();
    }

    public List<AgentModelProviderRow> listAvailable(Long userId) {
        return mapper.selectAvailableForUser(userId);
    }

    public List<AgentModelProviderRow> listAll() {
        return mapper.selectList(null);
    }

    public AgentModelProviderRow findAvailable(AvailableProviderQuery query) {
        return mapper.selectAvailableById(query.getProviderId(), query.getUserId());
    }

    public void save(PersistAgentProviderCommand command) {
        AgentModelProviderRow row = command.getRow();
        if (row.getId() == null) {
            mapper.insert(row);
        } else {
            mapper.updateById(row);
        }
    }

    public void delete(Long id) {
        try {
            mapper.deleteById(id);
        } catch (DataIntegrityViolationException ex) {
            throw new AgentException(AgentErrorCode.PROVIDER_IN_USE, ex);
        }
    }
}
