package com.blog.module.message.controller;

import com.blog.common.dto.Result;
import com.blog.module.message.entity.Message;
import com.blog.module.message.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 留言板 Controller
 */
@RestController
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    // ==================== 公共接口 ====================

    /** 获取已审核通过的留言（最多 50 条，用于弹幕墙展示） */
    @GetMapping("/api/messages")
    public Result<List<Message>> getApprovedMessages() {
        return Result.ok(messageService.getApprovedMessages());
    }

    /** 游客提交留言（提交后需审核） */
    @PostMapping("/api/messages")
    public Result<Message> submit(@RequestBody Message message) {
        return Result.ok(messageService.submitMessage(message));
    }

    // ==================== 管理接口 ====================

    /** 后台留言列表（含待审核的） */
    @GetMapping("/api/admin/messages")
    public Result<List<Message>> adminList() {
        return Result.ok(messageService.adminListMessages());
    }

    /** 审核通过一条留言 */
    @PutMapping("/api/admin/messages/{id}/approve")
    public Result<?> approve(@PathVariable Long id) {
        messageService.approveMessage(id);
        return Result.ok();
    }

    /** 删除留言 */
    @DeleteMapping("/api/admin/messages/{id}")
    public Result<?> delete(@PathVariable Long id) {
        messageService.deleteMessage(id);
        return Result.ok();
    }
}
