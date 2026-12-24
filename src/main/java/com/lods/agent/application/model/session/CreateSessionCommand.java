package com.lods.agent.application.model.session;

import lombok.*;

/**
 * 创建 Agent 会话的应用命令。
 */
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class CreateSessionCommand {
    private Long ownerUserId;
    private String agentCode;
}
