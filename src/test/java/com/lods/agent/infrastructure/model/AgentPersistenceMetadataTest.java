package com.lods.agent.infrastructure.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.lods.agent.infrastructure.model.run.AgentRunEventRow;
import com.lods.agent.infrastructure.model.run.AgentRunRow;
import com.lods.agent.infrastructure.model.session.AgentSessionRow;
import com.lods.agent.infrastructure.model.turn.AgentTurnRow;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AgentPersistenceMetadataTest {

    @Test
    void businessIdsAreExplicitInputsAndRunEventKeepsAutoIncrementKey() throws Exception {
        assertInputId(AgentSessionRow.class);
        assertInputId(AgentTurnRow.class);
        assertInputId(AgentRunRow.class);

        TableId runEventId = AgentRunEventRow.class.getDeclaredField("id")
                .getAnnotation(TableId.class);
        assertThat(runEventId).isNotNull();
        assertThat(runEventId.type()).isEqualTo(IdType.AUTO);
    }

    private void assertInputId(Class<?> rowType) throws Exception {
        TableId tableId = rowType.getDeclaredField("id").getAnnotation(TableId.class);
        assertThat(tableId).isNotNull();
        assertThat(tableId.type()).isEqualTo(IdType.INPUT);
    }
}
