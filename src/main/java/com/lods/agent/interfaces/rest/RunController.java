package com.lods.agent.interfaces.rest;

import com.lods.agent.application.model.run.RunResult;
import com.lods.agent.application.service.run.AgentRunQueryService;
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
            @RequestHeader("X-MS-User-Id") Long userId,
            @PathVariable String runId) {
        RunAccessInput input = RunAccessInput.builder()
                .userId(userId)
                .runId(runId)
                .build();
        RunResult result = runQueryService.get(assembler.toRunQuery(input));
        return DataResponse.success(assembler.toRunView(result));
    }

    @GetMapping(value = "/{runId}/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamEvents(
            @RequestHeader("X-MS-User-Id") Long userId,
            @RequestHeader("X-MS-After-Seq") long afterSeq,
            @PathVariable String runId) {
        RunAccessInput input = RunAccessInput.builder()
                .userId(userId)
                .runId(runId)
                .afterSeq(afterSeq)
                .build();
        return runSseService.open(input);
    }
}
