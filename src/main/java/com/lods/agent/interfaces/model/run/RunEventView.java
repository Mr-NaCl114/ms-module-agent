package com.lods.agent.interfaces.model.run;

import lombok.*;

import java.util.Map;

/**
 * SSE 事件统一包络；持久事件按 seq 去重并可断线回放。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class RunEventView {
    private Integer schemaVersion;
    private String runId;
    private Long seq;
    private String type;
    private Map<String, Object> data;
}
