package com.blog.module.friend.controller;

import com.blog.common.dto.Result;
import com.blog.module.friend.entity.FriendLink;
import com.blog.module.friend.service.FriendLinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 友情链接 Controller
 */
@RestController
@RequiredArgsConstructor
public class FriendController {

    private final FriendLinkService friendLinkService;

    /** 前台友链列表（按 sortOrder 升序排列） */
    @GetMapping("/api/friends")
    public Result<List<FriendLink>> list() {
        return Result.ok(friendLinkService.listFriends());
    }

    /** 添加友链 */
    @PostMapping("/api/admin/friends")
    public Result<FriendLink> create(@RequestBody FriendLink friendLink) {
        return Result.ok(friendLinkService.createFriend(friendLink));
    }

    /** 编辑友链 */
    @PutMapping("/api/admin/friends/{id}")
    public Result<FriendLink> update(@PathVariable Long id, @RequestBody FriendLink friendLink) {
        return Result.ok(friendLinkService.updateFriend(id, friendLink));
    }

    /** 删除友链 */
    @DeleteMapping("/api/admin/friends/{id}")
    public Result<?> delete(@PathVariable Long id) {
        friendLinkService.deleteFriend(id);
        return Result.ok();
    }
}
