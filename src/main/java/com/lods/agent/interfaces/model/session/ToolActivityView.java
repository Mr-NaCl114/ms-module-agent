package com.lods.agent.interfaces.model.session;

import com.lods.agent.domain.model.run.ToolActivityStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 活动 Run 的工具调用展示项。
 * 核心跳转：Run Event 回放 -> 前端工具活动。
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToolActivityView {
    private String callId;
    private String name;
    private ToolActivityStatus status;
}
