package com.lods.agent.interfaces.model.session;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionMessageInput {
    private Long userId;
    private String sessionId;
    private long afterSeq;
}
