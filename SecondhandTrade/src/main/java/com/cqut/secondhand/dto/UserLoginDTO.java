package com.cqut.secondhand.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/** 登录请求体：用户名/手机号 + 密码。 */
@Data
public class UserLoginDTO {
    @NotBlank(message = "学号或手机号不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}
