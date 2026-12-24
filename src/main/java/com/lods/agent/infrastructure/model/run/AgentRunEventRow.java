package com.lods.agent.infrastructure.model.run;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * ms_agent_run_event 持久化行。
 */
@Getter
@Setter
@NoArgsConstructor
@TableName("ms_agent_run_event")
public class AgentRunEventRow {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String eventId;
    private String runId;
    private Long seq;
    private String type;
    private String payloadJson;
    private Instant occurredAt;
}
