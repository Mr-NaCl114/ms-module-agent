package com.lods.agent.domain.model.session;

import lombok.*;

/**
 * 按会话标识与所有者查询会话的领域查询。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AgentSessionQuery {
    private String sessionId;
    private Long ownerUserId;
}
