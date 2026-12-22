package com.lods.agent.interfaces.rest;

import com.lods.agent.application.service.approval.ApprovalService;
import com.lods.agent.application.service.approval.ApprovalResolutionService;
import com.lods.agent.application.service.run.AgentRunQueryService;
import com.lods.agent.interfaces.assembler.RunInterfaceAssembler;
import com.lods.agent.interfaces.sse.RunSseService;
import com.lods.agent.interfaces.model.approval.ApprovalView;
import com.lods.agent.interfaces.model.approval.DecisionRequest;
import com.lods.agent.interfaces.model.run.RunView;
import com.lods.agent.interfaces.model.run.RunAccessInput;
import com.lods.agent.interfaces.model.approval.ApprovalResolveInput;
import com.lods.agent.interfaces.model.run.RunStreamInput;
import com.lods.types.response.DataResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * 提供 Run 查询、SSE 事件流、取消、待审批查询和审批决策接口。
 * 应用层由 {@link AgentRunQueryService} 查询或取消 Run，{@link ApprovalService}
 * 管理审批与恢复材料，{@link AgentRunDispatcher} 异步恢复执行；{@link RunSseService}
 * 负责接口层事件流订阅。核心跳转：HTTP 请求 -> RunController -> 上述应用服务。
 */
@RestController
@RequestMapping("/api/ai/runs")
@RequiredArgsConstructor
public class RunController {

    private final AgentRunQueryService runService;
    private final ApprovalService approvalService;
    private final ApprovalResolutionService approvalResolutionService;
    private final RunSseService runSseService;
    private final RunInterfaceAssembler assembler;

    @GetMapping("/{runId}")
    public DataResponse<RunView> get(@RequestHeader("X-MS-User-Id") Long userId,
                                     @PathVariable String runId) {
        return DataResponse.success(assembler.toView(runService.get(
                assembler.toQuery(new RunAccessInput(userId, runId)))));
    }

    @GetMapping(value = "/{runId}/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter events(@RequestHeader("X-MS-User-Id") Long userId,
                             @PathVariable String runId,
                             @RequestParam(defaultValue = "0") long afterSeq) {
        return runSseService.subscribe(new RunStreamInput(userId, runId, afterSeq));
    }

    @PostMapping("/{runId}/cancel")
    public DataResponse<RunView> cancel(@RequestHeader("X-MS-User-Id") Long userId,
                                        @PathVariable String runId) {
        return DataResponse.success(assembler.toView(runService.cancel(
                assembler.toQuery(new RunAccessInput(userId, runId)))));
    }

    @GetMapping("/{runId}/pending-actions")
    public DataResponse<ApprovalView> pending(@RequestHeader("X-MS-User-Id") Long userId,
                                              @PathVariable String runId) {
        return DataResponse.success(assembler.toView(approvalService.getPending(
                assembler.toApprovalQuery(new RunAccessInput(userId, runId)))));
    }

    @PostMapping("/{runId}/decisions")
    public DataResponse<RunView> decisions(
            @RequestHeader("X-MS-User-Id") Long userId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @PathVariable String runId,
            @Valid @RequestBody DecisionRequest request) {
        return DataResponse.success(assembler.toView(approvalResolutionService.resolve(
                assembler.toCommand(new ApprovalResolveInput(
                        userId, runId, idempotencyKey, request)))));
    }
}
