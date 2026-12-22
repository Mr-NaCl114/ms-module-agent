package com.lods.agent.interfaces.model.session;

import com.lods.agent.domain.model.session.MessageRole;
import java.time.Instant;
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
public class MessageView {
    private Long seq;
    private String eventId;
    private MessageRole role;
    private String content;
    private Boolean synthetic;
    private Instant occurredAt;
}
