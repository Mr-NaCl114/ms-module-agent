package com.lods.agent.domain.exception;

import com.lods.agent.core.error.AgentCoreErrorCode;
import com.lods.types.error.ProjectErrorCode;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class AgentErrorCodeTest {

    @Test
    void errorCodesAreUniquePrefixedAndUseChineseMessages() {
        var codes = Arrays.stream(AgentErrorCode.values()).toList();

        assertThat(codes).allSatisfy(error -> {
            assertThat(error.code()).startsWith("AGENT_");
            assertThat(error.message()).containsPattern("[\\u4e00-\\u9fa5]");
            assertThat(error.httpStatus()).isBetween(400, 599);
        });
        assertThat(codes).extracting(AgentErrorCode::code).doesNotHaveDuplicates();
        assertThat(codes).allMatch(ProjectErrorCode.class::isInstance);
    }

    @Test
    void agentExceptionOnlyAcceptsAgentErrorCode() {
        assertThat(AgentException.class.getConstructors()).allSatisfy(constructor ->
                assertFirstParameter(constructor, AgentErrorCode.class));
    }

    @Test
    void everyCoreCodeMapsToTheSameApplicationErrorCode() {
        assertThat(AgentCoreErrorCode.values()).allSatisfy(coreCode -> {
            AgentErrorCode mapped = AgentErrorCode.fromCode(coreCode.code());
            assertThat(mapped.code()).isEqualTo(coreCode.code());
            assertThat(mapped).isNotEqualTo(AgentErrorCode.EXECUTION_FAILED);
        });
    }

    private static void assertFirstParameter(Constructor<?> constructor, Class<?> expectedType) {
        assertThat(constructor.getParameterTypes()).isNotEmpty();
        assertThat(constructor.getParameterTypes()[0]).isEqualTo(expectedType);
    }
}
