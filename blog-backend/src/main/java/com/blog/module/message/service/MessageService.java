package com.blog.module.message.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.common.exception.BusinessException;
import com.blog.module.message.entity.Message;
import com.blog.module.message.mapper.MessageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageMapper messageMapper;

    /**
     * 获取所有已审核通过的留言（用于弹幕展示）
     */
    public List<Message> getApprovedMessages() {
        return messageMapper.selectList(
                new LambdaQueryWrapper<Message>()
                        .eq(Message::getIsApproved, 1)
                        .orderByDesc(Message::getCreateTime)
                        .last("LIMIT 50"));  // 最多展示50条
    }

    /**
     * 提交留言
     */
    public Message submitMessage(Message message) {
        if (message.getNickname() == null || message.getNickname().isBlank()) {
            throw new BusinessException("昵称不能为空");
        }
        if (message.getContent() == null || message.getContent().isBlank()) {
            throw new BusinessException("留言内容不能为空");
        }
        if (message.getContent().length() > 200) {
            throw new BusinessException("留言内容不能超过200字");
        }
        message.setIsApproved(0);  // 默认待审核
        messageMapper.insert(message);
        return message;
    }

    // ====== 管理接口 ======

    public List<Message> adminListMessages() {
        return messageMapper.selectList(
                new LambdaQueryWrapper<Message>()
                        .orderByDesc(Message::getCreateTime));
    }

    public void approveMessage(Long id) {
        Message message = messageMapper.selectById(id);
        if (message == null) {
            throw new BusinessException("留言不存在");
        }
        message.setIsApproved(1);
        messageMapper.updateById(message);
    }

    public void deleteMessage(Long id) {
        messageMapper.deleteById(id);
    }
}
