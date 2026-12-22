package com.lods.agent.interfaces.rest;

import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.types.response.BaseResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void mapsProjectExceptionWithoutExposingRawCodes() {
        assertResponse(
                handler.handleProjectException(new AgentException(AgentErrorCode.SESSION_NOT_FOUND)),
                AgentErrorCode.SESSION_NOT_FOUND);
    }

    @Test
    void mapsCommonMvcErrorsToAgentErrorCodes() {
        assertResponse(handler.handleMissingParameter(), AgentErrorCode.PARAMETER_MISSING);
        assertResponse(handler.handleHandlerMethodValidation(), AgentErrorCode.PARAMETER_INVALID);
        assertResponse(handler.handleTypeMismatch(), AgentErrorCode.PARAMETER_TYPE_INVALID);
        assertResponse(handler.handleUnreadableBody(), AgentErrorCode.REQUEST_BODY_INVALID);
        assertResponse(handler.handleUnsupportedMediaType(), AgentErrorCode.MEDIA_TYPE_UNSUPPORTED);
        assertResponse(handler.handleMethodNotSupported(), AgentErrorCode.METHOD_NOT_ALLOWED);
        assertResponse(handler.handleNotFound(), AgentErrorCode.ENDPOINT_NOT_FOUND);
        assertResponse(handler.handleOther(new IllegalStateException("test")),
                AgentErrorCode.INTERNAL_ERROR);
    }

    private static void assertResponse(ResponseEntity<BaseResponse> response,
                                       AgentErrorCode errorCode) {
        assertThat(response.getStatusCode().value()).isEqualTo(errorCode.httpStatus());
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo(errorCode.code());
        assertThat(response.getBody().getMsg()).isNotBlank();
    }
}
