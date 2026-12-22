package com.lods.agent.core.error;

import com.lods.types.error.ProjectErrorCode;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class AgentCoreErrorCodeTest {

    @Test
    void coreErrorCodesAreUniquePrefixedAndUseChineseMessages() {
        var codes = Arrays.stream(AgentCoreErrorCode.values()).toList();

        assertThat(codes).allSatisfy(error -> {
            assertThat(error.code()).startsWith("AGENT_");
            assertThat(error.message()).containsPattern("[\\u4e00-\\u9fa5]");
            assertThat(error.httpStatus()).isBetween(400, 599);
        });
        assertThat(codes).extracting(AgentCoreErrorCode::code).doesNotHaveDuplicates();
        assertThat(codes).allMatch(ProjectErrorCode.class::isInstance);
    }

    @Test
    void coreExceptionOnlyAcceptsCoreErrorCode() {
        assertThat(AgentCoreException.class.getConstructors()).allSatisfy(constructor ->
                assertFirstParameter(constructor, AgentCoreErrorCode.class));
    }

    private static void assertFirstParameter(Constructor<?> constructor, Class<?> expectedType) {
        assertThat(constructor.getParameterTypes()).isNotEmpty();
        assertThat(constructor.getParameterTypes()[0]).isEqualTo(expectedType);
    }
}
