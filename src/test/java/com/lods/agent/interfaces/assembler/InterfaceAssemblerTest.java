package com.lods.agent.interfaces.assembler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lods.agent.application.model.run.RunEventResult;
import com.lods.agent.application.model.session.SessionResult;
import com.lods.agent.model.run.RunEventType;
import com.lods.agent.interfaces.model.run.RunEventView;
import com.lods.agent.interfaces.model.session.SessionView;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class InterfaceAssemblerTest {

    @Test
    void serializesOwnerUserIdAsExactString() throws Exception {
        InterfaceAssembler assembler = Mappers.getMapper(InterfaceAssembler.class);

        SessionView view = assembler.toSessionView(SessionResult.builder()
                .ownerUserId(100000000000000041L)
                .build());

        assertThat(view.getOwnerUserId()).isEqualTo("100000000000000041");
        assertThat(new ObjectMapper().writeValueAsString(view))
                .contains("\"ownerUserId\":\"100000000000000041\"");
    }

    @Test
    void serializesRunEventWithoutEventId() throws Exception {
        InterfaceAssembler assembler = Mappers.getMapper(InterfaceAssembler.class);

        RunEventView view = assembler.toRunEventView(RunEventResult.builder()
                .runId("run-1")
                .seq(3L)
                .type(RunEventType.MODEL_TEXT_DELTA)
                .occurredAt(Instant.parse("2026-12-25T01:02:03Z"))
                .data(Map.of("delta", "hello"))
                .build());

        assertThat(new ObjectMapper().findAndRegisterModules().writeValueAsString(view))
                .contains("\"seq\":3")
                .doesNotContain("\"eventId\"");
    }
}
