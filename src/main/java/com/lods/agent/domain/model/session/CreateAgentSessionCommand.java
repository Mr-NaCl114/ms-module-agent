package com.lods.agent.domain.model.session;

import lombok.*;

/**
 * 创建会话的领域命令。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class CreateAgentSessionCommand {
    private Long ownerUserId;
    private String agentCode;
}
