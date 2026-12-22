package com.lods.agent.interfaces.rest;

import com.lods.agent.application.service.session.AgentSessionService;
import com.lods.agent.application.service.session.AgentSessionSnapshotService;
import com.lods.agent.application.service.turn.AgentTurnService;
import com.lods.agent.application.model.turn.TurnAcceptedResult;
import com.lods.agent.interfaces.assembler.SessionInterfaceAssembler;
import com.lods.agent.interfaces.model.session.MessageDeltaView;
import com.lods.agent.interfaces.model.session.SessionSnapshotView;
import com.lods.agent.interfaces.model.session.SessionCreateRequest;
import com.lods.agent.interfaces.model.session.SessionView;
import com.lods.agent.interfaces.model.turn.TurnAcceptedView;
import com.lods.agent.interfaces.model.turn.TurnCreateRequest;
import com.lods.agent.interfaces.model.session.SessionAccessInput;
import com.lods.agent.interfaces.model.session.SessionCreateInput;
import com.lods.agent.interfaces.model.session.SessionMessageInput;
import com.lods.agent.interfaces.model.turn.TurnCreateInput;
import com.lods.types.response.BaseResponse;
import com.lods.types.response.DataResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 提供会话列表、创建、关闭、快照、增量消息和用户轮次提交接口。
 * 应用层由 {@link AgentSessionService} 管理会话生命周期，{@link AgentSessionSnapshotService}
 * 生成快照与增量视图，{@link AgentTurnService} 接纳轮次并完成 Run 派发。
 */
@RestController
@RequestMapping("/api/ai/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final AgentSessionService sessionService;
    private final AgentTurnService turnService;
    private final AgentSessionSnapshotService snapshotService;
    private final SessionInterfaceAssembler assembler;

    @GetMapping
    public DataResponse<List<SessionView>> list(@RequestHeader("X-MS-User-Id") Long userId) {
        return DataResponse.success(assembler.toViews(sessionService.list(userId)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DataResponse<SessionView> create(@RequestHeader("X-MS-User-Id") Long userId,
                                            @Valid @RequestBody SessionCreateRequest request) {
        return DataResponse.success(assembler.toView(sessionService.create(
                assembler.toCommand(new SessionCreateInput(userId, request)))));
    }

    @GetMapping("/{id}")
    public DataResponse<SessionView> get(@RequestHeader("X-MS-User-Id") Long userId,
                                         @PathVariable String id) {
        return DataResponse.success(assembler.toView(sessionService.get(
                assembler.toQuery(new SessionAccessInput(userId, id)))));
    }

    @DeleteMapping("/{id}")
    public BaseResponse close(@RequestHeader("X-MS-User-Id") Long userId,
                              @PathVariable String id) {
        sessionService.close(assembler.toCloseCommand(new SessionAccessInput(userId, id)));
        return BaseResponse.success();
    }

    @GetMapping("/{id}/messages")
    public DataResponse<MessageDeltaView> messages(@RequestHeader("X-MS-User-Id") Long userId,
                                                   @PathVariable String id,
                                                   @RequestParam(defaultValue = "0") long afterSeq) {
        return DataResponse.success(assembler.toView(snapshotService.delta(
                assembler.toQuery(new SessionMessageInput(userId, id, afterSeq)))));
    }

    @GetMapping("/{id}/snapshot")
    public DataResponse<SessionSnapshotView> snapshot(@RequestHeader("X-MS-User-Id") Long userId,
                                                      @PathVariable String id) {
        return DataResponse.success(assembler.toView(snapshotService.snapshot(
                assembler.toSnapshotQuery(new SessionAccessInput(userId, id)))));
    }

    @PostMapping("/{id}/turns")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public DataResponse<TurnAcceptedView> createTurn(
            @RequestHeader("X-MS-User-Id") Long userId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @PathVariable String id,
            @Valid @RequestBody TurnCreateRequest request) {
        TurnAcceptedResult result = turnService.accept(assembler.toCommand(
                new TurnCreateInput(userId, id, idempotencyKey, request)));
        return DataResponse.success(assembler.toView(result));
    }
}
