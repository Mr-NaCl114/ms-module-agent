package com.lods.agent.interfaces.model.session;

import com.lods.agent.interfaces.model.approval.ApprovalView;
import com.lods.agent.interfaces.model.run.RunView;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 活动 Run 的可恢复前端快照。
 * 核心跳转：Run/Event/Approval 查询 -> SessionSnapshotView。
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActiveRunSnapshotView {
    private RunView run;
    private Long eventCursor;
    private String assistantDraft;
    private List<ToolActivityView> toolActivities;
    private ApprovalView pendingActions;
}
