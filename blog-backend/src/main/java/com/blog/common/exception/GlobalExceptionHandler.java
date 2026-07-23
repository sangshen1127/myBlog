package com.blog.common.exception;

import com.blog.common.dto.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器 — 兜底所有 Controller 抛出的异常，统一转成 Result 返回给前端
 *
 * ========== Spring 如何找到这个类？ ==========
 * @RestControllerAdvice = @ControllerAdvice + @ResponseBody
 * 它告诉 Spring：「我是全局异常处理类，所有 Controller 抛出的异常都由我来管」
 * 方法返回的对象会自动以 JSON 格式写入 HTTP 响应体
 *
 * ========== 异常处理优先级（从上到下，精准匹配优先） ==========
 * 1. BusinessException → 业务异常，返回自定义错误码和消息（最常用）
 * 2. BindException     → 参数校验失败（如 @Valid 注解校验不通过时自动抛出）
 * 3. Exception         → 兜底，捕获所有未知异常（必须加上，不然用户看到 500 空白页）
 */
@Slf4j  // Lombok：自动生成 log 对象，可以直接写 log.warn(...) / log.error(...)
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常（最常用）
     * 比如：文章不存在、昵称不能为空、密码错误等
     */
    @ExceptionHandler(BusinessException.class)
    public Result<?> handleBusinessException(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }

    /**
     * 处理参数校验失败（如 @Valid 校验不通过时 Spring 会自动抛出 BindException）
     * 把所有字段错误拼成一句话返回给前端，比如："title: 标题不能为空; content: 内容不能为空"
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)  // 设置 HTTP 响应状态码为 400
    public Result<?> handleBindException(BindException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("参数校验失败");
        return Result.fail(400, msg);
    }

    /**
     * 兜底处理 — 捕获所有未被上面方法处理的异常（如 NullPointerException 等）
     * 不把具体原因暴露给前端（安全考虑），只返回"服务器内部错误"
     * 同时用 log.error 打印完整堆栈到后台日志，方便排查
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<?> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.fail("服务器内部错误");
    }
}
