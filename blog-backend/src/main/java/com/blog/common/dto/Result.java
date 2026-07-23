package com.blog.common.dto;

import lombok.Data;

/**
 * 统一响应格式 — 所有接口返回给前端的数据都包在这一层
 *
 * ========== 为什么需要这个类？ ==========
 * 前端（Vue）调用后端 API 时，需要知道三件事：
 *   1. 成功还是失败？   → code 字段（200成功, 404找不到, 500服务器错误）
 *   2. 提示信息是什么？ → msg 字段
 *   3. 返回的数据是啥？ → data 字段（泛型，可以是 Article、List<Tag> 等任意类型）
 *
 * 例如前端收到的 JSON：
 *   {"code":200, "msg":"操作成功", "data":{"id":1, "title":"我的第一篇文章"}}
 *
 * ========== <T> 泛型是什么？ ==========
 * Result<Article>   → data 里是 Article 对象
 * Result<String>    → data 里是 String
 * Result<List<Article>> → data 里是文章数组
 * 泛型让 IDEA 帮你做类型检查，写代码时不容易出错
 *
 * ========== 为什么不直接 new Result() ？ ==========
 * 构造方法是 private 的，必须通过静态工厂方法创建，这样代码更语义化：
 *   Result.ok(article)        → 一看就知道：成功了，返回文章数据
 *   Result.fail("出错了")      → 一看就知道：失败了
 *   Result.notFound("...")    → 一看就知道：资源不存在，会给前端返回 404
 */
@Data  // Lombok：自动生成 getter/setter/toString/equals/hashCode
public class Result<T> {

    /** HTTP 状态码：200=成功, 400=参数错误, 401=未登录, 403=无权限, 404=不存在, 500=服务器错误 */
    private int code;

    /** 给前端看的提示消息 */
    private String msg;

    /** 实际返回的数据，泛型 T 代表任意类型 */
    private T data;

    // constructor 设为 private，禁止外部直接 new Result()
    private Result(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    // ==================== 成功响应的快捷方法 ====================

    /** 成功 + 返回数据（最常用）。例：Result.ok(article) */
    public static <T> Result<T> ok(T data) {
        return new Result<>(200, "操作成功", data);
    }

    /** 成功 + 不返回数据（用于删除、更新等操作） */
    public static <T> Result<T> ok() {
        return ok(null);
    }

    /** 成功 + 自定义消息 + 数据 */
    public static <T> Result<T> ok(String msg, T data) {
        return new Result<>(200, msg, data);
    }

    // ==================== 失败响应的快捷方法 ====================

    /** 自定义错误码 + 错误消息 */
    public static <T> Result<T> fail(int code, String msg) {
        return new Result<>(code, msg, null);
    }

    /** 服务器内部错误（500），只需传错误消息 */
    public static <T> Result<T> fail(String msg) {
        return new Result<>(500, msg, null);
    }

    /** 资源不存在（404） */
    public static <T> Result<T> notFound(String msg) {
        return new Result<>(404, msg, null);
    }

    /** 未登录（401），访问需要登录的接口时会收到这个 */
    public static <T> Result<T> unauthorized(String msg) {
        return new Result<>(401, msg, null);
    }

    /** 无权限（403），已登陆但没有操作权限 */
    public static <T> Result<T> forbidden(String msg) {
        return new Result<>(403, msg, null);
    }
}
