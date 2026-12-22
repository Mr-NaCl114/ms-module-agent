package com.lods.agent.application.assembler;

import com.lods.agent.application.model.turn.AcceptTurnCommand;
import com.lods.agent.application.model.turn.TurnAcceptedResult;
import com.lods.agent.domain.model.turn.AcceptAgentTurnCommand;
import com.lods.agent.domain.model.turn.AcceptedTurnResult;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

/**
 * 轮次 application 与 domain 对象之间的隐式转换。
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TurnAssembler {
    AcceptAgentTurnCommand toCommand(AcceptTurnCommand source);

    TurnAcceptedResult toResult(AcceptedTurnResult source);
}
