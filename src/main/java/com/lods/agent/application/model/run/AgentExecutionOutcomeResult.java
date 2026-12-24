package com.lods.agent.application.model.run;

import lombok.*;

/**
 * 内核执行结局的应用层值对象。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AgentExecutionOutcomeResult {
    private String status;
    private String finalText;
    private String errorCode;
    private String errorMessage;
    private ModelUsageResult usage;
}
