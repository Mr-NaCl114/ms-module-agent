package com.lods.agent.interfaces.rest;

import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.types.error.ProjectErrorCode;
import com.lods.types.error.ProjectException;
import com.lods.types.response.BaseResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestCookieException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Agent HTTP 异常出口，将框架异常和业务异常统一转换为中文错误响应。
 * 核心跳转：Controller -> {@link GlobalExceptionHandler} -> {@link BaseResponse}。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProjectException.class)
    public ResponseEntity<BaseResponse> handleProjectException(ProjectException exception) {
        return response(exception.getErrorCode(), exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception) {
        return response(AgentErrorCode.PARAMETER_VALIDATION_FAILED,
                validationMessage(exception.getBindingResult()));
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<BaseResponse> handleBind(BindException exception) {
        return response(AgentErrorCode.PARAMETER_VALIDATION_FAILED,
                validationMessage(exception.getBindingResult()));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<BaseResponse> handleHandlerMethodValidation() {
        return response(AgentErrorCode.PARAMETER_INVALID);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<BaseResponse> handleConstraintViolation(
            ConstraintViolationException exception) {
        String message = exception.getConstraintViolations().stream()
                .findFirst()
                .map(violation -> violation.getPropertyPath().toString())
                .filter(value -> value != null && !value.isBlank())
                .orElse(AgentErrorCode.PARAMETER_INVALID.message());
        return response(AgentErrorCode.PARAMETER_VALIDATION_FAILED,
                AgentErrorCode.PARAMETER_VALIDATION_FAILED.format(message));
    }

    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            MissingRequestHeaderException.class,
            MissingRequestCookieException.class
    })
    public ResponseEntity<BaseResponse> handleMissingParameter() {
        return response(AgentErrorCode.PARAMETER_MISSING);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<BaseResponse> handleTypeMismatch() {
        return response(AgentErrorCode.PARAMETER_TYPE_INVALID);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<BaseResponse> handleUnreadableBody() {
        return response(AgentErrorCode.REQUEST_BODY_INVALID);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<BaseResponse> handleUnsupportedMediaType() {
        return response(AgentErrorCode.MEDIA_TYPE_UNSUPPORTED);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<BaseResponse> handleMethodNotSupported() {
        return response(AgentErrorCode.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<BaseResponse> handleNotFound() {
        return response(AgentErrorCode.ENDPOINT_NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<BaseResponse> handleOther(Exception exception) {
        log.error("Agent 未处理异常", exception);
        return response(AgentErrorCode.INTERNAL_ERROR);
    }

    private static String validationMessage(BindingResult bindingResult) {
        String message = bindingResult.getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField())
                .filter(value -> value != null && !value.isBlank())
                .orElse(AgentErrorCode.PARAMETER_INVALID.message());
        return AgentErrorCode.PARAMETER_VALIDATION_FAILED.format(message);
    }

    private static ResponseEntity<BaseResponse> response(ProjectErrorCode errorCode) {
        return response(errorCode, errorCode.message());
    }

    private static ResponseEntity<BaseResponse> response(ProjectErrorCode errorCode, String message) {
        return ResponseEntity.status(errorCode.httpStatus())
                .body(BaseResponse.failure(errorCode, message, ""));
    }
}
