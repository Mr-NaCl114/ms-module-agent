package com.lods.agent.infrastructure.model.provider;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lods.agent.domain.model.provider.ProviderScope;
import com.lods.agent.domain.model.provider.ReasoningEffort;
import com.lods.agent.infrastructure.repo.ReasoningEffortTypeHandler;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.ibatis.type.EnumTypeHandler;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@TableName(value = "ms_agent_model_provider", autoResultMap = true)
public class AgentModelProviderRow {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField(typeHandler = EnumTypeHandler.class)
    private ProviderScope scope;
    private Long ownerUserId;
    private String name;
    private String baseUrl;
    private String model;
    private Integer contextWindow;
    private Integer maxOutputTokens;
    @TableField(typeHandler = ReasoningEffortTypeHandler.class)
    private ReasoningEffort reasoningEffort;
    private Boolean enabled;
    private String defaultKey;
    private String apiKeyCiphertext;
    private String apiKeyHint;
    private Integer version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
