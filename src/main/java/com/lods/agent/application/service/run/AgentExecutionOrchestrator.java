package com.lods.agent.application.service.run;

import com.lods.agent.application.model.run.AgentExecutionContext;
import com.lods.agent.application.model.run.AgentExecutionOutcomeResult;
import com.lods.agent.application.model.run.AgentExecutionResumeCommand;
import com.lods.agent.application.model.run.AgentExecutionStartCommand;
import com.lods.agent.application.model.run.AgentRunSnapshot;
import com.lods.agent.application.model.run.AppendRunEventCommand;
import com.lods.agent.application.model.run.CompleteAgentRunCommand;
import com.lods.agent.application.model.run.FailAgentRunCommand;

import com.lods.agent.application.support.AgentJsonCodec;
import com.lods.agent.application.port.AgentLoopFactory;
import com.lods.agent.application.model.run.AgentLoopCreateCommand;
import com.lods.agent.application.port.AgentRuntimePort;
import com.lods.agent.application.model.runtime.AgentRuntimeSettings;
import com.lods.agent.application.port.AgentToolCatalog;
import com.lods.agent.application.assembler.ApprovalAssembler;
import com.lods.agent.application.model.approval.CreatePendingApprovalCommand;
import com.lods.agent.core.engine.AgentKernel;
import com.lods.agent.core.assembler.AgentCoreAssembler;
import com.lods.agent.core.error.AgentCoreException;
import com.lods.agent.core.model.event.AgentEventType;
import com.lods.agent.core.model.engine.AgentExecutionKind;
import com.lods.agent.core.model.engine.AgentExecutionOutcome;
import com.lods.agent.core.model.engine.AgentExecutionRequest;
import com.lods.agent.core.model.engine.AgentKernelExecutionCommand;
import com.lods.agent.core.model.engine.AgentKernelResumeCommand;
import com.lods.agent.core.model.model.AgentModelTurn;
import com.lods.agent.core.model.event.AgentRunEvent;
import com.lods.agent.core.model.tool.AgentToolExecutionResult;
import com.lods.agent.core.model.tool.ToolDecisionCommand;
import com.lods.agent.core.spi.AgentLoopPort;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.domain.model.definition.AgentDefinition;
import com.lods.agent.domain.model.run.AgentRun;
import com.lods.agent.domain.model.session.AgentSession;
import com.lods.agent.domain.model.turn.AgentTurn;
import com.lods.agent.domain.model.run.RunState;
import com.lods.agent.application.service.approval.ApprovalService;
import com.lods.agent.application.service.provider.ProviderService;
import com.lods.agent.application.model.provider.ProviderAvailabilityQuery;
import com.lods.agent.application.model.provider.ProviderKeyResolveCommand;
import com.lods.agent.application.model.provider.ResolvedProviderResult;
import com.lods.agent.domain.service.definition.AgentDefinitionDomainService;
import com.lods.agent.domain.service.run.AgentRunDomainService;
import com.lods.agent.domain.model.run.RunTransitionCommand;
import com.lods.agent.domain.model.run.SaveAgentRunCommand;
import com.lods.agent.domain.service.session.AgentSessionDomainService;
import com.lods.agent.domain.service.turn.AgentTurnDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/**
 * 任务执行编排：冻结运行配置、调用 Agent core、处理结局并持久化状态。
 * 核心跳转：{@link AgentRunDispatcher} -> {@link AgentExecutionOrchestrator} -> {@link AgentKernel}。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgentExecutionOrchestrator {

    private final AgentRunDomainService runDomainService;
    private final AgentTurnDomainService turnDomainService;
    private final AgentSessionDomainService sessionDomainService;
    private final AgentDefinitionDomainService definitionDomainService;
    private final ProviderService providerService;
    private final ApprovalService approvalService;
    private final AgentLoopFactory loopFactory;
    private final AgentToolCatalog toolCatalog;
    private final AgentRunEventService eventService;
    private final AgentRunFinalizationService finalizationService;
    private final AgentKernel agentKernel;
    private final AgentRuntimePort runtimePort;
    private final ApprovalAssembler approvalAssembler;
    private final AgentJsonCodec jsonCodec;
    private final Clock clock;

    public void execute(AgentExecutionStartCommand command) {
        String runId = command.getRunId();
        AgentRun run = requireRun(runId);
        if (run.state() != RunState.ACCEPTED) {
            return;
        }
        AgentTurn turn = requireTurn(run.getTurnId());
        AtomicReference<AgentRun> current = new AtomicReference<>(transition(run, RunState.PREPARING, true));
        AtomicInteger modelCalls = new AtomicInteger();
        AtomicInteger toolCalls = new AtomicInteger();
        try {
            eventService.append(new AppendRunEventCommand(runId, AgentEventType.RUN_STARTED, Map.of()));
            AgentSession session = requireSession(run.getSessionId());
            AgentDefinition definition = requireDefinition(session.getAgentDefinitionId());
            ResolvedProviderResult provider = requireProvider(
                    session.getProviderId(), session.getOwnerUserId());
            AgentRunSnapshot snapshot = snapshot(definition, provider);
            saveSnapshot(runId, snapshot);
            current.set(transition(current.get(), RunState.RUNNING_MODEL, true));

            String apiKey = providerService.resolveApiKey(new ProviderKeyResolveCommand(
                    provider.getId(), session.getOwnerUserId(),
                    command.getProviderCredential(), turn.getIdempotencyKey()));
            AgentLoopPort<AgentModelTurn, AgentToolExecutionResult> loop = loopFactory.create(
                    new AgentLoopCreateCommand(
                            snapshot.getBaseUrl(), apiKey, snapshot.getModel(),
                            snapshot.getMaxOutputTokens(), snapshot.getReasoningEffort()));
            apiKey = null;

            AgentExecutionRequest request = AgentCoreAssembler.INSTANCE.toRequest(
                    executionContext(snapshot, turn));
            AgentExecutionOutcome outcome = agentKernel.execute(new AgentKernelExecutionCommand<>(
                    request, loop, eventSink(current, modelCalls, toolCalls)));
            applyOutcome(runId, current, turn,
                    AgentCoreAssembler.INSTANCE.toResult(outcome), modelCalls.get(), toolCalls.get());
        } catch (Throwable error) {
            handleFailure(runId, current, turn, error, modelCalls.get(), toolCalls.get());
        }
    }

    public void resume(AgentExecutionResumeCommand command) {
        String runId = command.getRunId();
        AgentRun run = requireRun(runId);
        if (run.state() != RunState.RUNNING_TOOLS) {
            return;
        }
        AgentTurn turn = requireTurn(run.getTurnId());
        AtomicReference<AgentRun> current = new AtomicReference<>(run);
        AtomicInteger modelCalls = new AtomicInteger(0);
        AtomicInteger toolCalls = new AtomicInteger(command.getDecisions().size());
        try {
            AgentRunSnapshot snapshot = readSnapshot(run);
            current.set(transition(current.get(), RunState.RUNNING_MODEL, true));
            ResolvedProviderResult provider = requireProviderBySnapshot(snapshot, current.get());
            String apiKey = providerService.resolveApiKey(new ProviderKeyResolveCommand(
                    provider.getId(), provider.getOwnerUserId(),
                    command.getProviderCredential(), command.getDecisionIdempotencyKey()));
            AgentLoopPort<AgentModelTurn, AgentToolExecutionResult> loop = loopFactory.create(
                    new AgentLoopCreateCommand(
                            snapshot.getBaseUrl(), apiKey, snapshot.getModel(),
                            snapshot.getMaxOutputTokens(), snapshot.getReasoningEffort()));
            apiKey = null;
            AgentExecutionRequest request = AgentCoreAssembler.INSTANCE.toRequest(
                    executionContext(snapshot, turn));
            AgentExecutionOutcome outcome = agentKernel.resume(new AgentKernelResumeCommand<>(
                    request, command.getPausedSessionEventId(),
                    approvalAssembler.toCore(command.getDecisions()), loop,
                    eventSink(current, modelCalls, toolCalls)));
            applyOutcome(runId, current, turn,
                    AgentCoreAssembler.INSTANCE.toResult(outcome), modelCalls.get(), toolCalls.get());
        } catch (Throwable error) {
            handleFailure(runId, current, turn, error, modelCalls.get(), toolCalls.get());
        }
    }

    private void applyOutcome(String runId,
                              AtomicReference<AgentRun> current,
                              AgentTurn turn,
                              AgentExecutionOutcomeResult outcome,
                              int modelCalls,
                              int toolCalls) {
        switch (outcome.getKind()) {
            case COMPLETED -> finalizationService.complete(
                    new CompleteAgentRunCommand(runId, outcome, modelCalls, toolCalls));
            case WAITING_USER -> {
                approvalService.createPending(new CreatePendingApprovalCommand(
                        current.get().getId(), turn.getId(), turn.getDeadline(),
                        outcome.getPausedSessionEventId(), outcome.getAwaitingToolCallKeys()));
                current.set(runDomainService.findById(runId));
            }
            case CANCELLED -> finalizationService.fail(
                    new FailAgentRunCommand(runId, AgentExecutionKind.CANCELLED,
                            AgentErrorCode.RUN_CANCELLED, modelCalls, toolCalls));
            case CONTEXT_OVERFLOW -> finalizationService.fail(
                    new FailAgentRunCommand(runId, AgentExecutionKind.CONTEXT_OVERFLOW,
                            outcomeError(outcome, AgentErrorCode.CONTEXT_OVERFLOW), modelCalls, toolCalls));
            case LIMIT_EXCEEDED -> finalizationService.fail(
                    new FailAgentRunCommand(runId, AgentExecutionKind.LIMIT_EXCEEDED,
                            outcomeError(outcome, AgentErrorCode.LIMIT_EXCEEDED), modelCalls, toolCalls));
            case INTERRUPTED -> finalizationService.fail(
                    new FailAgentRunCommand(runId, AgentExecutionKind.INTERRUPTED,
                            AgentErrorCode.LEASE_EXPIRED, modelCalls, toolCalls));
            case FAILED -> finalizationService.fail(
                    new FailAgentRunCommand(runId, AgentExecutionKind.FAILED,
                            outcomeError(outcome, AgentErrorCode.EXECUTION_FAILED), modelCalls, toolCalls));
        }
    }

    private AgentErrorCode outcomeError(AgentExecutionOutcomeResult outcome, AgentErrorCode fallback) {
        return outcome.getErrorCode() == null
                ? fallback : AgentErrorCode.fromCode(outcome.getErrorCode());
    }

    private Consumer<AgentRunEvent> eventSink(
            AtomicReference<AgentRun> current,
            AtomicInteger modelCalls,
            AtomicInteger toolCalls) {
        return event -> {
            try {
                if (event.type() == AgentEventType.MODEL_ITERATION) {
                    modelCalls.incrementAndGet();
                }
                if (event.type() == AgentEventType.TOOL_REQUESTED) {
                    Object calls = event.data().get("calls");
                    int count = calls instanceof List<?> list ? list.size() : 1;
                    toolCalls.addAndGet(count);
                    current.set(transitionIf(current.get(), RunState.RUNNING_MODEL, RunState.RUNNING_TOOLS));
                } else if (event.type() == AgentEventType.TOOL_COMPLETED) {
                    current.set(transitionIf(current.get(), RunState.RUNNING_TOOLS, RunState.RUNNING_MODEL));
                }
                eventService.append(new AppendRunEventCommand(
                        current.get().getId(), event.type(), event.data()));
            } catch (AgentException ex) {
                throw ex;
            } catch (Exception ex) {
                throw new AgentException(AgentErrorCode.RUN_EVENT_FAILED, ex);
            }
        };
    }

    private void handleFailure(String runId,
                               AtomicReference<AgentRun> current,
                               AgentTurn turn,
                               Throwable error,
                               int modelCalls,
                               int toolCalls) {
        AgentRun latest = runDomainService.findById(runId);
        if (latest == null || latest.state().terminal()) {
            return;
        }
        AgentErrorCode errorCode = AgentErrorCode.EXECUTION_FAILED;
        if (error instanceof AgentException agentException) {
            errorCode = agentException.getErrorCode();
        } else if (error instanceof AgentCoreException coreException) {
            errorCode = AgentErrorCode.fromCode(coreException.getErrorCode().code());
        } else {
            log.error("Unexpected Agent failure runId={}", runId, error);
        }
        finalizationService.fail(new FailAgentRunCommand(
                runId, executionKind(errorCode), errorCode, modelCalls, toolCalls));
    }

    private AgentExecutionKind executionKind(AgentErrorCode errorCode) {
        return switch (errorCode) {
            case CONTEXT_OVERFLOW -> AgentExecutionKind.CONTEXT_OVERFLOW;
            case LIMIT_EXCEEDED -> AgentExecutionKind.LIMIT_EXCEEDED;
            case RUN_CANCELLED -> AgentExecutionKind.CANCELLED;
            case LEASE_EXPIRED -> AgentExecutionKind.INTERRUPTED;
            default -> AgentExecutionKind.FAILED;
        };
    }

    private AgentRun transition(AgentRun run, RunState target, boolean lease) {
        int changed = runDomainService.transition(new RunTransitionCommand(
                run.getId(), run.getStatus(), target.name(), run.getVersion(), runtimePort.instanceId(),
                lease ? LocalDateTime.now(clock).plus(runtimePort.settings().getLeaseDuration()) : null,
                LocalDateTime.now(clock)));
        if (changed != 1) {
            AgentRun latest = runDomainService.findById(run.getId());
            if (latest != null && latest.state().terminal()) {
                throw new AgentException(AgentErrorCode.RUN_CANCELLED);
            }
            throw new AgentException(AgentErrorCode.RUN_STATE_CHANGED);
        }
        return runDomainService.findById(run.getId());
    }

    private AgentRun transitionIf(AgentRun run, RunState from, RunState to) {
        if (run.state() != from) {
            return run;
        }
        runDomainService.transition(new RunTransitionCommand(
                run.getId(), from.name(), to.name(), run.getVersion(), runtimePort.instanceId(),
                LocalDateTime.now(clock).plus(runtimePort.settings().getLeaseDuration()),
                LocalDateTime.now(clock)));
        return runDomainService.findById(run.getId());
    }

    private AgentRunSnapshot snapshot(AgentDefinition definition, ResolvedProviderResult provider) {
        AgentRuntimeSettings settings = runtimePort.settings();
        return new AgentRunSnapshot(
                definition.getId(), definition.getAgentCode(), definition.getName(),
                definition.getRoleDescription(), definition.getSystemPrompt(), definition.getToolPrompt(),
                definition.getVersion(), provider.getId(), provider.getScope(), provider.getVersion(),
                provider.getBaseUrl(), provider.getModel(), provider.getContextWindow(),
                provider.getMaxOutputTokens(), provider.getReasoningEffort(),
                settings.getMaxModelCalls(), settings.getMaxToolCalls(),
                settings.getMaxToolResultChars(), settings.getContextTriggerRatio(),
                settings.getContextRetainRatio());
    }

    private void saveSnapshot(String runId, AgentRunSnapshot snapshot) {
        AgentRun run = runDomainService.findById(runId);
        run.setConfigSnapshotJson(
                jsonCodec.write(snapshot, AgentErrorCode.CONFIG_SNAPSHOT_FAILED));
        run.setUpdatedAt(LocalDateTime.now(clock));
        runDomainService.save(new SaveAgentRunCommand(run));
        eventService.append(new AppendRunEventCommand(runId, AgentEventType.CONFIG_FROZEN, Map.of(
                "agentCode", snapshot.getAgentCode(),
                "providerId", snapshot.getProviderId(),
                "model", snapshot.getModel())));
    }

    private AgentRunSnapshot readSnapshot(AgentRun run) {
        return jsonCodec.read(
                run.getConfigSnapshotJson(), AgentRunSnapshot.class, AgentErrorCode.RUN_SNAPSHOT_INVALID);
    }

    private AgentExecutionContext executionContext(AgentRunSnapshot snapshot, AgentTurn turn) {
        return new AgentExecutionContext(
                turn.getSessionId(), turn.getFinalRunId(), snapshot.getAgentCode(), snapshot.getAgentName(),
                snapshot.getRoleDescription(), snapshot.getSystemPrompt(), snapshot.getToolPrompt(), turn.getContent(),
                snapshot.getModel(), snapshot.getContextWindow(), snapshot.getMaxOutputTokens(),
                snapshot.getMaxModelCalls(), snapshot.getMaxToolCalls(), snapshot.getMaxToolResultChars(),
                snapshot.getContextTriggerRatio(), snapshot.getContextRetainRatio(), toolCatalog.names());
    }

    private AgentRun requireRun(String runId) {
        AgentRun run = runDomainService.findById(runId);
        if (run == null) {
            throw new AgentException(AgentErrorCode.RUN_NOT_FOUND);
        }
        return run;
    }

    private AgentTurn requireTurn(String turnId) {
        AgentTurn turn = turnDomainService.findById(turnId);
        if (turn == null) {
            throw new AgentException(AgentErrorCode.TURN_MISSING);
        }
        return turn;
    }

    private AgentSession requireSession(String sessionId) {
        AgentSession session = sessionDomainService.findById(sessionId);
        if (session == null) {
            throw new AgentException(AgentErrorCode.SESSION_RECORD_MISSING);
        }
        return session;
    }

    private AgentDefinition requireDefinition(Long id) {
        AgentDefinition definition = definitionDomainService.findById(id);
        if (definition == null || !Boolean.TRUE.equals(definition.getEnabled())) {
            throw new AgentException(AgentErrorCode.AGENT_NOT_CONFIGURED);
        }
        return definition;
    }

    private ResolvedProviderResult requireProvider(Long id, Long userId) {
        return providerService.resolveProvider(new ProviderAvailabilityQuery(id, userId));
    }

    private ResolvedProviderResult requireProviderBySnapshot(AgentRunSnapshot snapshot, AgentRun run) {
        AgentSession session = requireSession(run.getSessionId());
        ResolvedProviderResult provider = requireProvider(
                snapshot.getProviderId(), session.getOwnerUserId());
        if (!snapshot.getProviderVersion().equals(provider.getVersion())) {
            log.warn("Provider config changed after run snapshot runId={} snapshotVersion={} currentVersion={}",
                    run.getId(), snapshot.getProviderVersion(), provider.getVersion());
        }
        return provider;
    }

}
