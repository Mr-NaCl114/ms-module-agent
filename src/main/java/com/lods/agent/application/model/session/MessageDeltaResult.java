package com.lods.agent.application.model.session;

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
public class MessageDeltaResult {
    private Long fromSeq;
    private Long nextCursor;
    private Boolean resetRequired;
    private List<MessageResult> messages;
}
