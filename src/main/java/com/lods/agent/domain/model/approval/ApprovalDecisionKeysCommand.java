package com.lods.agent.domain.model.approval;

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
public class ApprovalDecisionKeysCommand {
    private List<String> expectedKeys;
    private List<String> requestedKeys;
}
