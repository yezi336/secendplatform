package com.cqut.secondhand.exception;

import com.cqut.secondhand.vo.ResultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.Set;

/**
 * 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理参数验证异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResultVO<?> handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        log.error("参数验证异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI());

        BindingResult bindingResult = e.getBindingResult();
        StringBuilder errorMsg = new StringBuilder();
        for (FieldError fieldError : bindingResult.getFieldErrors()) {
            errorMsg.append(fieldError.getField()).append(": ").append(fieldError.getDefaultMessage()).append("; ");
        }

        return ResultVO.badRequest(errorMsg.toString());
    }

    /**
     * 处理参数绑定异常
     */
    @ExceptionHandler(BindException.class)
    public ResultVO<?> handleBindException(BindException e, HttpServletRequest request) {
        log.error("参数绑定异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI());

        BindingResult bindingResult = e.getBindingResult();
        StringBuilder errorMsg = new StringBuilder();
        for (FieldError fieldError : bindingResult.getFieldErrors()) {
            errorMsg.append(fieldError.getField()).append(": ").append(fieldError.getDefaultMessage()).append("; ");
        }

        return ResultVO.badRequest(errorMsg.toString());
    }

    /**
     * 处理参数验证异常（单个参数）
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResultVO<?> handleConstraintViolationException(ConstraintViolationException e, HttpServletRequest request) {
        log.error("参数验证异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI());

        Set<ConstraintViolation<?>> violations = e.getConstraintViolations();
        StringBuilder errorMsg = new StringBuilder();
        for (ConstraintViolation<?> violation : violations) {
            errorMsg.append(violation.getMessage()).append("; ");
        }

        return ResultVO.badRequest(errorMsg.toString());
    }

    /**
     * 处理业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public ResultVO<?> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.error("业务异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI());
        return ResultVO.error(e.getCode(), e.getMessage());
    }

    /**
     * 数据库表缺失等 SQL 结构问题（常见于未执行迁移脚本）
     */
    @ExceptionHandler(BadSqlGrammarException.class)
    public ResultVO<?> handleBadSqlGrammarException(BadSqlGrammarException e, HttpServletRequest request) {
        log.error("SQL 异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI(), e);
        String m = e.getMessage() != null ? e.getMessage() : "";
        if (m.contains("private_message")) {
            return ResultVO.internalError("私信功能需创建数据表：请在数据库执行 sql/migration_private_message.sql（或完整 schema.sql）后重试");
        }
        if (m.contains("receiver_read") || m.contains("owner_read") || m.contains("parent_author_read")) {
            return ResultVO.internalError("请执行 sql/migration_inbox_read_flags.sql、sql/migration_parent_author_read.sql（或完整 schema.sql）添加未读字段后重试");
        }
        return ResultVO.internalError("系统繁忙，请稍后再试");
    }

    /**
     * 处理系统异常
     */
    @ExceptionHandler(Exception.class)
    public ResultVO<?> handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI(), e);
        return ResultVO.internalError("系统繁忙，请稍后再试");
    }
}