package com.lods.agent.domain.model.run;

import lombok.*;

/**
 * 创建运行的领域命令。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class CreateAgentRunCommand {
    private String sessionId;
    private String turnId;
}
