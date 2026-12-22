package com.lods.agent.interfaces.model.session;

import jakarta.validation.constraints.Size;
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
public class SessionCreateRequest {
    @Size(max = 255)
    private String title;
    private Long providerId;
}
