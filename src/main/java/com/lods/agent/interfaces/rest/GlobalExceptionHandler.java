package com.lods.agent.interfaces.rest;

import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.types.error.ProjectErrorCode;
import com.lods.types.error.ProjectException;
import com.lods.types.response.BaseResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Agent HTTP 异常出口，把领域与基础设施异常统一转为受控响应。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ProjectException.class)
    public ResponseEntity<BaseResponse> handleProjectException(ProjectException exception) {
        return response(exception.getErrorCode(), exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception) {
        return response(AgentErrorCode.PARAMETER_INVALID,
                validationMessage(exception.getBindingResult()));
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<BaseResponse> handleBind(BindException exception) {
        return response(AgentErrorCode.PARAMETER_INVALID,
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
                .map(ConstraintViolation::getMessage)
                .filter(StringUtils::isNotBlank)
                .orElse("参数不合法");
        return response(AgentErrorCode.PARAMETER_INVALID, message);
    }

    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            MissingRequestHeaderException.class
    })
    public ResponseEntity<BaseResponse> handleMissingParameter() {
        return response(AgentErrorCode.PARAMETER_INVALID, "缺少必要参数");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<BaseResponse> handleTypeMismatch() {
        return response(AgentErrorCode.PARAMETER_INVALID, "参数类型错误");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<BaseResponse> handleUnreadableBody() {
        return response(AgentErrorCode.PARAMETER_INVALID, "请求体格式错误");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<BaseResponse> handleUnsupportedMediaType() {
        return response(AgentErrorCode.PARAMETER_INVALID, "不支持的媒体类型");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<BaseResponse> handleMethodNotSupported() {
        return response(AgentErrorCode.PARAMETER_INVALID, "不支持的请求方法");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<BaseResponse> handleNotFound() {
        return response(AgentErrorCode.SESSION_NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<BaseResponse> handleOther(Exception exception) {
        log.error("Agent 未处理异常", exception);
        return response(AgentErrorCode.INTERNAL_ERROR);
    }

    private String validationMessage(BindingResult bindingResult) {
        return bindingResult.getFieldErrors().stream()
                .findFirst()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .filter(StringUtils::isNotBlank)
                .orElse(AgentErrorCode.PARAMETER_INVALID.message());
    }

    private ResponseEntity<BaseResponse> response(ProjectErrorCode errorCode) {
        return response(errorCode, errorCode.message());
    }

    private ResponseEntity<BaseResponse> response(ProjectErrorCode errorCode, String message) {
        return ResponseEntity.status(errorCode.httpStatus())
                .contentType(MediaType.APPLICATION_JSON)
                .body(BaseResponse.failure(errorCode, message, ""));
    }
}
