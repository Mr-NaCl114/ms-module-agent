package com.lods.agent.interfaces.rest;

import com.lods.agent.application.model.run.RunResult;
import com.lods.agent.application.service.run.AgentRunQueryService;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.interfaces.assembler.InterfaceAssembler;
import com.lods.agent.interfaces.model.run.RunAccessInput;
import com.lods.agent.interfaces.model.run.RunView;
import com.lods.agent.interfaces.sse.RunSseService;
import com.lods.types.response.DataResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * 运行状态和 SSE 事件流入口。
 */
@RestController
@RequestMapping("/api/ai/runs")
@RequiredArgsConstructor
public class RunController {

    private final AgentRunQueryService runQueryService;
    private final RunSseService runSseService;
    private final InterfaceAssembler assembler;

    @GetMapping("/{runId}")
    public DataResponse<RunView> getRun(
            @RequestHeader(value = "X-MS-User-Id", required = false) Long userId,
            @PathVariable String runId) {
        RunAccessInput input = RunAccessInput.builder()
                .userId(requireUser(userId))
                .runId(runId)
                .build();
        RunResult result = runQueryService.get(assembler.toRunQuery(input));
        return DataResponse.success(assembler.toRunView(result));
    }

    @GetMapping(value = "/{runId}/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamEvents(
            @RequestHeader(value = "X-MS-User-Id", required = false) Long userId,
            @RequestHeader(value = "Last-Event-ID", required = false) String lastEventId,
            @PathVariable String runId,
            @RequestParam(value = "afterSeq", required = false) Long afterSeq) {
        long cursor = afterSeq != null ? afterSeq : parseLastEventId(lastEventId);
        RunAccessInput input = RunAccessInput.builder()
                .userId(requireUser(userId))
                .runId(runId)
                .afterSeq(cursor)
                .build();
        return runSseService.open(input);
    }

    private long parseLastEventId(String lastEventId) {
        if (lastEventId == null || lastEventId.isBlank()) {
            return 0L;
        }
        try {
            return Math.max(0L, Long.parseLong(lastEventId));
        } catch (NumberFormatException exception) {
            throw new AgentException(AgentErrorCode.PARAMETER_INVALID, "Last-Event-ID");
        }
    }

    private Long requireUser(Long userId) {
        if (userId == null || userId <= 0) {
            throw new AgentException(AgentErrorCode.PRINCIPAL_MISSING);
        }
        return userId;
    }
}
