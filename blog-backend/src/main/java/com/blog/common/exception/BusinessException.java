package com.blog.common.exception;

import lombok.Getter;

/**
 * 自定义业务异常 — 表示"用户操作不符合预期"
 *
 * ========== 为什么用异常而不是 if-else 返回错误？ ==========
 * 不用异常（代码嵌套很深）：
 *   if (name == null) return Result.fail("名字不能为空");
 *   if (article == null) return Result.fail("文章不存在");
 *   if (!hasPermission) return Result.fail("无权限");
 *   // ... 正常业务逻辑写在这里，前面三个 if 已经占了半个屏幕
 *
 * 用异常（代码扁平化）：
 *   if (name == null) throw new BusinessException("名字不能为空");
 *   if (article == null) throw new BusinessException(404, "文章不存在");
 *   // ... 正常业务逻辑直接从这开始，没有嵌套
 *
 * 异常被抛出后，GlobalExceptionHandler 会统一捕获并转成 Result 对象返回前端。
 *
 * 继承 RuntimeException = 非受检异常，调用者不需要写 try-catch
 */
@Getter  // Lombok：生成 getCode() 方法（GlobalExceptionHandler 需要 getCode() 拿到错误码）
public class BusinessException extends RuntimeException {

    /** HTTP 状态码，如 404（未找到）、400（参数错误）、500（服务器错误） */
    private final int code;

    /** 带自定义状态码的构造方法 */
    public BusinessException(int code, String message) {
        super(message);  // 调用父类 RuntimeException 的构造方法，设置异常消息
        this.code = code;
    }

    /** 默认状态码 500（服务器内部错误）的构造方法 */
    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }
}
