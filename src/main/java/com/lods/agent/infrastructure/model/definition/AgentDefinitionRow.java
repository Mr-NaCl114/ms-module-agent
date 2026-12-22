package com.lods.agent.infrastructure.model.definition;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@TableName("ms_agent_definition")
public class AgentDefinitionRow {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String systemKey;
    private String agentCode;
    private String name;
    private String roleDescription;
    private String systemPrompt;
    private String toolPrompt;
    private Boolean enabled;
    private Integer version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
