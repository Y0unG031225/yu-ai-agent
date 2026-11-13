package com.yupi.yuaiagent.exception;

import com.yupi.yuaiagent.common.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException ex) {
        ErrorCode error = ex.getErrorCode();
        return ResponseEntity.status(error.status())
                .body(ApiResponse.error(error.code(), error.message()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpectedException(Exception ex, WebRequest request) {
        return handleExceptionInternal(
                ex, null, HttpHeaders.EMPTY, HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        if (status.is5xxServerError()) {
            log.error("请求处理失败", ex);
        }

        String message = getClientMessage(ex, status);
        return super.handleExceptionInternal(
                ex, ApiResponse.error(status.value(), message), headers, status, request);
    }

    private String getClientMessage(Exception ex, HttpStatusCode status) {
        if (ex instanceof MethodArgumentNotValidException validationException) {
            var fieldError = validationException.getBindingResult().getFieldError();
            if (fieldError != null && !fieldError.isBindingFailure()
                    && fieldError.getDefaultMessage() != null) {
                return fieldError.getField() + " " + fieldError.getDefaultMessage();
            }
        }

        if (ex instanceof HttpMessageNotReadableException) {
            return "请求体缺失或格式错误";
        }

        return switch (status.value()) {
            case 400 -> "请求参数错误";
            case 404 -> "请求地址不存在";
            case 405 -> "请求方法不支持";
            case 415 -> "请求内容类型不支持";
            default -> status.is5xxServerError() ? "服务暂时不可用" : "请求失败";
        };
    }
}