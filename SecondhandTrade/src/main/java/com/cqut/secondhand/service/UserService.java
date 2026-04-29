package com.cqut.secondhand.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cqut.secondhand.dto.UserLoginDTO;
import com.cqut.secondhand.dto.UserRegisterDTO;
import com.cqut.secondhand.entity.User;
import com.cqut.secondhand.vo.ResultVO;

import javax.servlet.http.HttpServletRequest;

/**
 * 用户领域服务：注册登录、资料、密码重置、注销等。
 */
public interface UserService {

    // 用户认证相关方法
    ResultVO<?> register(UserRegisterDTO registerDTO);
    ResultVO<?> login(UserLoginDTO loginDTO);
    ResultVO<?> logout(HttpServletRequest request);

    // 用户信息管理方法
    ResultVO<?> getUserInfo(Long userId);
    ResultVO<?> updateUserInfo(User user);
    ResultVO<?> updatePassword(Long userId, String oldPassword, String newPassword);
    ResultVO<?> resetPassword(String email, String newPassword);
    /** 忘记密码：发送验证码（验证手机号是否已注册） */
    ResultVO<?> sendResetCode(String phone);
    /** 忘记密码：手机号+验证码+新密码 重置 */
    ResultVO<?> resetPasswordByPhone(String phone, String code, String newPassword);
    ResultVO<?> updateAvatar(Long userId, String avatarUrl);

    // 用户管理方法（分页查询）
    IPage<User> getUserList(Page<User> page, String keyword, String college, Integer userType);

    // 用户状态管理方法
    ResultVO<?> updateUserStatus(Long userId, Integer status);
    ResultVO<?> deleteUser(Long userId);
}