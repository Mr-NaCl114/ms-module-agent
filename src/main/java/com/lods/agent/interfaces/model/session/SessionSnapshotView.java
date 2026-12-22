package com.lods.agent.interfaces.model.session;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 会话首次加载的一致性快照。
 * 核心跳转：Session/Message/Run 查询 -> AI 前端 Session 缓存。
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionSnapshotView {
    private SessionView session;
    private Long messageCursor;
    private List<MessageView> messages;
    private ActiveRunSnapshotView activeRun;
}
