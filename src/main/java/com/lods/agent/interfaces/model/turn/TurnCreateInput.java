package com.lods.agent.interfaces.model.turn;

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
public class TurnCreateInput {
    private Long userId;
    private String sessionId;
    private String idempotencyKey;
    private TurnCreateRequest request;
}
