package com.lods.agent.domain.model.turn;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TurnIdempotencyQuery {
    private String sessionId;
    private String idempotencyKey;
}
