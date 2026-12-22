package com.lods.agent.infrastructure.model.session;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MessageSyncRow {
    private Long seq;
    private String eventId;
    private String messageType;
    private String content;
    private Boolean synthetic;
    private LocalDateTime occurredAt;
}
