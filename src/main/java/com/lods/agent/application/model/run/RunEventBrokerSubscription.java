package com.lods.agent.application.model.run;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 单机实时事件订阅结果，携带注册前的有界事件历史。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RunEventBrokerSubscription {
    private List<RunEventResult> history;
    private boolean historyComplete;
    private AutoCloseable close;
}
