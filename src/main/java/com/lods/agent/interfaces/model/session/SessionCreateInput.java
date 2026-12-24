package com.lods.agent.interfaces.model.session;

import lombok.*;

/**
 * 控制器提取用户身份后的会话创建输入。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class SessionCreateInput {
    private Long userId;
    private String agentCode;
}
