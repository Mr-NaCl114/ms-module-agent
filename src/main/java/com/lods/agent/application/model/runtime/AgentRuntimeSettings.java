package com.lods.agent.application.model.runtime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Duration;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentRuntimeSettings {
    private Duration sessionTtl;
    private Duration runEventRetention;
    private Duration runDeadline;
    private Duration leaseDuration;
    private Duration heartbeatInterval;
    private Duration approvalTtl;
    private int maxModelCalls;
    private int maxToolCalls;
    private int maxToolResultChars;
    private double contextTriggerRatio;
    private double contextRetainRatio;
    private int maxConcurrency;
}
