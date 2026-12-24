package com.lods.agent.application.model.run;

import com.lods.agent.model.run.RunState;
import lombok.*;

import java.time.Instant;

/**
 * 运行状态应用层结果。
 */
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class RunResult {
    private String id;
    private String sessionId;
    private String turnId;
    private RunState state;
    private Long lastEventSeq;
    private String errorCode;
    private String errorMessage;
    private String eventsUrl;
    private Instant createdAt;
    private Instant updatedAt;
}
