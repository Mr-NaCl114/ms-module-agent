package com.lods.agent.infrastructure.repo.mapper;

import com.lods.agent.infrastructure.model.memory.AgentMemoryEventInsert;
import com.lods.agent.infrastructure.model.memory.AgentMemoryEventRow;
import com.lods.agent.infrastructure.model.memory.AgentMemorySessionRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Spring AI 会话存储的 MyBatis 映射。
 * 核心跳转：{@link com.lods.agent.infrastructure.repo.AgentMemorySessionRepository} -> ms_agent_memory_session*。
 */
@Mapper
public interface AgentMemorySessionMapper {

    int upsertSession(@Param("sessionId") String sessionId,
                      @Param("createdAt") LocalDateTime createdAt,
                      @Param("expiresAt") LocalDateTime expiresAt,
                      @Param("metadata") String metadata);

    int insertSessionIfAbsent(@Param("sessionId") String sessionId,
                              @Param("createdAt") LocalDateTime createdAt,
                              @Param("expiresAt") LocalDateTime expiresAt,
                              @Param("metadata") String metadata);

    AgentMemorySessionRow selectSessionById(@Param("sessionId") String sessionId);

    List<AgentMemorySessionRow> selectSessionsByIndex(@Param("name") String name,
                                                     @Param("value") String value);

    int deleteSessionIndex(@Param("sessionId") String sessionId);

    int insertSessionIndex(@Param("sessionId") String sessionId,
                           @Param("name") String name,
                           @Param("value") String value);

    List<String> selectExpiredSessionIds(@Param("before") LocalDateTime before);

    int deleteSessionIfExpired(@Param("sessionId") String sessionId,
                               @Param("before") LocalDateTime before);

    int deleteSession(@Param("sessionId") String sessionId);

    int incrementEventVersion(@Param("sessionId") String sessionId);

    int decrementEventVersion(@Param("sessionId") String sessionId);

    int casIncrementEventVersion(@Param("sessionId") String sessionId,
                                 @Param("expectedVersion") long expectedVersion);

    Long selectEventVersion(@Param("sessionId") String sessionId);

    String selectEventOwner(@Param("eventId") String eventId);

    List<String> selectEventIds(@Param("ids") List<String> ids);

    int insertEvent(@Param("event") AgentMemoryEventInsert event);

    int insertEvents(@Param("events") List<AgentMemoryEventInsert> events);

    List<AgentMemoryEventRow> selectEventsBySession(@Param("sessionId") String sessionId);
}
