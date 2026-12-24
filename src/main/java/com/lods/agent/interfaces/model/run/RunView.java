package com.lods.agent.interfaces.model.run;

import lombok.*;

import java.time.Instant;

/**
 * 运行状态 HTTP 响应模型。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class RunView {
    private String id;
    private String sessionId;
    private String turnId;
    private String state;
    private Long lastEventSeq;
    private String errorCode;
    private String errorMessage;
    private String eventsUrl;
    private Instant createdAt;
    private Instant updatedAt;
}
