package com.lods.agent.infrastructure.model.turn;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FindTurnByIdempotencyQuery {
    private String sessionId;
    private String idempotencyKey;
}
