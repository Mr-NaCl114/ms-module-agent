package com.lods.agent.application.model.session;

import com.lods.agent.application.model.approval.ApprovalResult;
import com.lods.agent.application.model.run.RunResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActiveRunSnapshotResult {
    private RunResult run;
    private Long eventCursor;
    private String assistantDraft;
    private List<ToolActivityResult> toolActivities;
    private ApprovalResult pendingActions;
}
