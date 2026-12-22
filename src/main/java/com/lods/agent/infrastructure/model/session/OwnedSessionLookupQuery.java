package com.lods.agent.infrastructure.model.session;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OwnedSessionLookupQuery {
    private Long userId;
    private int limit;
}
