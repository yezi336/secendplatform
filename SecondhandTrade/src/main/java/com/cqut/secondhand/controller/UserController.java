package com.cqut.secondhand.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cqut.secondhand.entity.User;
import com.cqut.secondhand.service.ChatService;
import com.cqut.secondhand.service.ProductMessageService;
import com.cqut.secondhand.service.UserCollectionService;
import com.cqut.secondhand.service.UserService;
import com.cqut.secondhand.vo.ResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户侧接口：资料、收藏、未读统计等与当前登录用户相关的操作。
 */
@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "用户管理接口", description = "用户管理相关接口")
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private UserCollectionService userCollectionService;
    @Autowired
    private ChatService chatService;
    @Autowired
    private ProductMessageService productMessageService;

    @GetMapping("/inbox-badge")
    @Operation(summary = "未读消息角标", description = "私信未读数、帖主收到的留言未读数")
    public ResultVO<Map<String, Long>> inboxBadge(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        Map<String, Long> m = new HashMap<>();
        m.put("privateUnread", chatService.countUnread(userId));
        m.put("productMessageUnread", productMessageService.countUnreadForOwner(userId));
        return ResultVO.success(m);
    }

    @GetMapping("/info")
    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的信息")
    public ResultVO<?> getCurrentUserInfo(HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.unauthorized("用户未登录");
            }
            return userService.getUserInfo(userId);
        } catch (Exception e) {
            return ResultVO.internalError("获取用户信息失败");
        }
    }

    @GetMapping("/info/{userId}")
    @Operation(summary = "获取指定用户信息", description = "根据用户ID获取用户信息")
    public ResultVO<?> getUserInfoById(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long userId) {
        return userService.getUserInfo(userId);
    }

    @PutMapping("/info")
    @Operation(summary = "更新用户信息", description = "更新用户基本信息")
    public ResultVO<?> updateUserInfo(@RequestBody User user) {
        return userService.updateUserInfo(user);
    }

    @PostMapping("/password/update")
    @Operation(summary = "修改密码", description = "修改用户密码")
    public ResultVO<?> updatePassword(
            @Parameter(description = "用户ID", required = true)
            @RequestParam @NotNull Long userId,
            @Parameter(description = "原密码", required = true)
            @RequestParam @NotNull String oldPassword,
            @Parameter(description = "新密码", required = true)
            @RequestParam @NotNull String newPassword) {
        return userService.updatePassword(userId, oldPassword, newPassword);
    }

    @PostMapping("/password/reset")
    @Operation(summary = "重置密码", description = "通过邮箱重置密码")
    public ResultVO<?> resetPassword(
            @Parameter(description = "邮箱", required = true)
            @RequestParam @NotNull String email,
            @Parameter(description = "新密码", required = true)
            @RequestParam @NotNull String newPassword) {
        return userService.resetPassword(email, newPassword);
    }

    @PostMapping("/avatar/update")
    @Operation(summary = "更新头像", description = "更新用户头像")
    public ResultVO<?> updateAvatar(
            @Parameter(description = "用户ID", required = true)
            @RequestParam @NotNull Long userId,
            @Parameter(description = "头像URL", required = true)
            @RequestParam @NotNull String avatarUrl) {
        return userService.updateAvatar(userId, avatarUrl);
    }

    @GetMapping("/list")
    @Operation(summary = "分页查询用户列表", description = "根据条件分页查询用户列表")
    public ResultVO<IPage<User>> getUserList(
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "搜索关键词")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "学院")
            @RequestParam(required = false) String college,
            @Parameter(description = "用户类型：1-学生，2-教师")
            @RequestParam(required = false) Integer userType) {

        Page<User> page = new Page<>(pageNum, pageSize);
        IPage<User> userPage = userService.getUserList(page, keyword, college, userType);
        return ResultVO.success(userPage);
    }

    @PostMapping("/status/update")
    @Operation(summary = "更新用户状态", description = "启用或禁用用户")
    public ResultVO<?> updateUserStatus(
            @Parameter(description = "用户ID", required = true)
            @RequestParam @NotNull Long userId,
            @Parameter(description = "状态：0-禁用，1-启用", required = true)
            @RequestParam @NotNull Integer status) {
        return userService.updateUserStatus(userId, status);
    }

    @DeleteMapping("/{userId}")
    @Operation(summary = "删除用户", description = "删除指定用户")
    public ResultVO<?> deleteUser(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long userId) {
        return userService.deleteUser(userId);
    }

    @GetMapping("/collection/list")
    @Operation(summary = "我的收藏列表")
    public ResultVO<?> myCollections(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        Page<Object> page = new Page<>(pageNum, pageSize);
        return ResultVO.success(userCollectionService.myCollectionPage(page, userId));
    }
}