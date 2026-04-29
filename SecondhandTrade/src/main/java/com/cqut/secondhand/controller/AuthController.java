package com.cqut.secondhand.controller;

import com.cqut.secondhand.dto.ResetPasswordByPhoneDTO;
import com.cqut.secondhand.dto.UserLoginDTO;
import com.cqut.secondhand.dto.UserRegisterDTO;
import com.cqut.secondhand.service.UserService;
import com.cqut.secondhand.vo.ResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotBlank;

/**
 * 认证接口：注册、登录、登出、手机验证码重置密码。
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "认证接口", description = "用户认证相关接口")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "新用户注册接口")
    public ResultVO<?> register(@Validated @RequestBody UserRegisterDTO registerDTO) {
        return userService.register(registerDTO);
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录接口")
    public ResultVO<?> login(@Validated @RequestBody UserLoginDTO loginDTO) {
        return userService.login(loginDTO);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户注销", description = "用户注销登录")
    public ResultVO<?> logout(HttpServletRequest request) {
        return userService.logout(request);
    }

    @PostMapping("/sendResetCode")
    @Operation(summary = "忘记密码-发送验证码", description = "验证手机号是否已注册并发送验证码（演示环境验证码见后端日志）")
    public ResultVO<?> sendResetCode(@RequestParam @NotBlank(message = "手机号不能为空") String phone) {
        return userService.sendResetCode(phone);
    }

    @PostMapping("/resetPasswordByPhone")
    @Operation(summary = "忘记密码-重置", description = "凭手机号+验证码+新密码重置密码")
    public ResultVO<?> resetPasswordByPhone(@Validated @RequestBody ResetPasswordByPhoneDTO dto) {
        return userService.resetPasswordByPhone(dto.getPhone(), dto.getCode(), dto.getNewPassword());
    }
}