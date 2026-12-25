package com.lods.agent.interfaces.rest;

import com.lods.agent.application.model.session.SessionResult;
import com.lods.agent.application.model.turn.TurnAcceptedResult;
import com.lods.agent.application.service.session.AgentSessionApplicationService;
import com.lods.agent.application.service.turn.AgentTurnApplicationService;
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
            @RequestHeader("X-MS-User-Id") Long userId,
            @Valid @RequestBody SessionCreateRequest request) {
        SessionCreateInput input = SessionCreateInput.builder()
                .userId(userId)
                .agentCode(request.getAgentCode())
                .build();
        SessionResult result =
                sessionApplicationService.create(assembler.toCreateSessionCommand(input));
        return DataResponse.success(assembler.toSessionView(result));
    }

    @PostMapping("/{sessionId}/turns")
    public ResponseEntity<DataResponse<TurnAcceptedView>> acceptTurn(
            @RequestHeader("X-MS-User-Id") Long userId,
            @PathVariable String sessionId,
            @Valid @RequestBody TurnCreateRequest request) {
        TurnCreateInput input = TurnCreateInput.builder()
                .userId(userId)
                .sessionId(sessionId)
                .content(request.getContent())
                .build();
        TurnAcceptedResult result =
                turnApplicationService.accept(assembler.toAcceptTurnCommand(input));
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(DataResponse.success(assembler.toTurnAcceptedView(result)));
    }
}
