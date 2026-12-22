package com.lods.agent.application.model.session;

import com.lods.agent.domain.model.session.MessageRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageResult {
    private Long seq;
    private String eventId;
    private MessageRole role;
    private String content;
    private Boolean synthetic;
    private Instant occurredAt;
}
