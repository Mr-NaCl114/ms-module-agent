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
public class SessionSnapshotResult {
    private SessionResult session;
    private Long messageCursor;
    private List<MessageResult> messages;
    private ActiveRunSnapshotResult activeRun;
}
