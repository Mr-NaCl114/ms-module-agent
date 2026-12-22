package com.lods.agent.infrastructure.repo.mapper;

import com.lods.agent.infrastructure.model.session.MessageSyncRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 会话展示消息和游标的 MyBatis 查询。
 * 核心跳转：AgentMessageSyncRepository -> 会话快照/增量服务。
 */
@Mapper
public interface MessageSyncMapper {
    List<MessageSyncRow> selectDisplayMessages(@Param("sessionId") String sessionId,
                                               @Param("afterSeq") long afterSeq);

    long selectMaxSeq(@Param("sessionId") String sessionId);
}
