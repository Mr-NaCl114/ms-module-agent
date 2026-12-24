package com.lods.agent.interfaces.rest;

import com.lods.agent.application.model.session.SessionResult;
import com.lods.agent.application.model.turn.TurnAcceptedResult;
import com.lods.agent.application.service.session.AgentSessionApplicationService;
import com.lods.agent.application.service.turn.AgentTurnApplicationService;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.interfaces.assembler.InterfaceAssembler;
import com.lods.agent.interfaces.model.session.SessionCreateInput;
import com.lods.agent.interfaces.model.session.SessionCreateRequest;
import com.lods.agent.interfaces.model.session.SessionView;
import com.lods.agent.interfaces.model.turn.TurnAcceptedView;
import com.lods.agent.interfaces.model.turn.TurnCreateInput;
import com.lods.agent.interfaces.model.turn.TurnCreateRequest;
import com.lods.types.response.DataResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Agent 会话与轮次入口，只做协议适配、身份提取与用例调用。
 */
@RestController
@RequestMapping("/api/ai/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final AgentSessionApplicationService sessionApplicationService;
    private final AgentTurnApplicationService turnApplicationService;
    private final InterfaceAssembler assembler;

    @PostMapping
    public DataResponse<SessionView> createSession(
            @RequestHeader(value = "X-MS-User-Id", required = false) Long userId,
            @Valid @RequestBody SessionCreateRequest request) {
        SessionCreateInput input = SessionCreateInput.builder()
                .userId(requireUser(userId))
                .agentCode(request.getAgentCode())
                .build();
        SessionResult result =
                sessionApplicationService.create(assembler.toCreateSessionCommand(input));
        return DataResponse.success(assembler.toSessionView(result));
    }

    @PostMapping("/{sessionId}/turns")
    public ResponseEntity<DataResponse<TurnAcceptedView>> acceptTurn(
            @RequestHeader(value = "X-MS-User-Id", required = false) Long userId,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @PathVariable String sessionId,
            @Valid @RequestBody TurnCreateRequest request) {
        if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.length() > 128) {
            throw new AgentException(AgentErrorCode.PARAMETER_INVALID, "Idempotency-Key");
        }
        TurnCreateInput input = TurnCreateInput.builder()
                .userId(requireUser(userId))
                .sessionId(sessionId)
                .idempotencyKey(idempotencyKey)
                .content(request.getContent())
                .build();
        TurnAcceptedResult result =
                turnApplicationService.accept(assembler.toAcceptTurnCommand(input));
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(DataResponse.success(assembler.toTurnAcceptedView(result)));
    }

    private Long requireUser(Long userId) {
        if (userId == null || userId <= 0) {
            throw new AgentException(AgentErrorCode.PRINCIPAL_MISSING);
        }
        return userId;
    }
}
