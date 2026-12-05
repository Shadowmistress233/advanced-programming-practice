package com.csu.campusloop.config;

import com.csu.campusloop.vo.Result;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * 全局异常处理器：统一返回 HTTP 200 + Result<Void>；
 * 若二进制文件流响应已提交，则记录日志并终止，避免向流中追加 JSON。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BizException.class)
    public Result<Void> handleBizException(BizException ex, HttpServletResponse response) {
        if (response != null && response.isCommitted()) {
            log.warn("Response already committed when BizException occurred: {}", ex.getMessage());
            return null;
        }
        return Result.fail(ex.getErrorCode(), ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidation(MethodArgumentNotValidException ex) {
        FieldError fieldError = ex.getBindingResult().getFieldError();
        String msg = fieldError != null ? fieldError.getDefaultMessage() : ErrorCode.PARAM_ERROR.getMsg();
        return Result.fail(ErrorCode.PARAM_ERROR, msg);
    }

    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException ex) {
        FieldError fieldError = ex.getBindingResult().getFieldError();
        String msg = fieldError != null ? fieldError.getDefaultMessage() : ErrorCode.PARAM_ERROR.getMsg();
        return Result.fail(ErrorCode.PARAM_ERROR, msg);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraintViolation(ConstraintViolationException ex) {
        Set<ConstraintViolation<?>> violations = ex.getConstraintViolations();
        String msg = violations.isEmpty() ? ErrorCode.PARAM_ERROR.getMsg()
                : violations.iterator().next().getMessage();
        return Result.fail(ErrorCode.PARAM_ERROR, msg);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class
    })
    public Result<Void> handleBadRequest(Exception ex) {
        log.warn("Invalid request parameter: {}", ex.getMessage());
        return Result.fail(ErrorCode.PARAM_ERROR, "请求参数格式不正确");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result<Void> handleMaxUploadSize(MaxUploadSizeExceededException ex) {
        log.warn("Upload size exceeded: {}", ex.getMessage());
        return Result.fail(ErrorCode.INVALID_IMAGE, "单张图片不能超过 2MB 或总大小超限");
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public Result<Void> handleDuplicateKey(DuplicateKeyException ex) {
        String message = ex.getMessage() != null ? ex.getMessage() : "";
        if (message.contains("uk_order_from")) {
            return Result.fail(ErrorCode.DUPLICATE_REVIEW);
        }
        if (message.contains("uk_activity_user")) {
            return Result.fail(ErrorCode.DUPLICATE_ACTIVITY_JOIN);
        }
        log.warn("Duplicate key conflict: {}", message);
        return Result.fail(ErrorCode.INVALID_STATE, "记录已存在，请勿重复提交");
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleUnexpected(Exception ex, HttpServletResponse response) {
        log.error("Unhandled system exception", ex);
        if (response != null && response.isCommitted()) {
            return null;
        }
        return Result.fail(ErrorCode.SYSTEM_ERROR);
    }
}
