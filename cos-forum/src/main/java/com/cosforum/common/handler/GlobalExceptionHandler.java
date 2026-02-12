package com.cosforum.common.handler;

import com.cosforum.common.ApiResponse;
import com.cosforum.common.ErrorCode;
import com.cosforum.common.exception.BusinessException;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ApiResponse<Void> handleBusiness(BusinessException ex) {
        return ApiResponse.fail(ex.getCode(), ex.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class, ConstraintViolationException.class})
    public ApiResponse<Void> handleValidation(Exception ex) {
        String msg = "validation failed";
        if (ex instanceof MethodArgumentNotValidException manv && manv.getBindingResult().getFieldError() != null) {
            msg = manv.getBindingResult().getFieldError().getDefaultMessage();
        } else if (ex instanceof BindException be && be.getFieldError() != null) {
            msg = be.getFieldError().getDefaultMessage();
        } else if (ex instanceof ConstraintViolationException cve && cve.getConstraintViolations().iterator().hasNext()) {
            msg = cve.getConstraintViolations().iterator().next().getMessage();
        }
        return ApiResponse.fail(ErrorCode.VALIDATION_FAILED.getCode(), msg);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ApiResponse<Void> handleBadRequest(HttpMessageNotReadableException ex) {
        return ApiResponse.fail(ErrorCode.BAD_REQUEST.getCode(), "invalid request body");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ApiResponse<Void> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException ex) {
        logger.warn("文件大小超过限制", ex);
        return ApiResponse.fail(413, "文件大小超过限制");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ApiResponse<Void> handleAccessDenied(AccessDeniedException ex) {
        logger.warn("访问被拒绝: {}", ex.getMessage());
        return ApiResponse.fail(ErrorCode.FORBIDDEN.getCode(), "没有权限访问该资源");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ApiResponse<Void> handleNoResourceFound(NoResourceFoundException ex) {
        // 静态资源未找到，无需打印堆栈，直接返回404
        return ApiResponse.fail(ErrorCode.NOT_FOUND.getCode(), "资源不存在: " + ex.getResourcePath());
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleOther(Exception ex) {
        logger.error("未处理的异常: {}", ex.getMessage(), ex);
        ex.printStackTrace();
        String message = ex.getMessage() != null ? ex.getMessage() : "服务器内部错误";
        return ApiResponse.fail(ErrorCode.SERVER_ERROR.getCode(), message);
    }
}

