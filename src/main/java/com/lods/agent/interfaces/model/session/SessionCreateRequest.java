package com.lods.agent.interfaces.model.session;

import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * 创建 Agent 会话的 HTTP 请求。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class SessionCreateRequest {
    @Size(max = 64, message = "agentCode 长度不能超过 64")
    private String agentCode;
}
