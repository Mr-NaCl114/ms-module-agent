package com.lods.agent.application.model.run;

import lombok.*;

/**
 * 当前运行的 Agent 配置快照。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AgentDefinitionResult {
    private String agentCode;
    private String systemPrompt;
    private String toolPrompt;
    private Boolean demoToolEnabled;
}
