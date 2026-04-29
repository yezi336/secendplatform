package com.cqut.secondhand.dto;

import lombok.Data;
import javax.validation.constraints.*;

/** 注册请求体：用户名、密码、学号等校验字段。 */
@Data
public class UserRegisterDTO {
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度为3-50个字符")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度为6-20个字符")
    private String password;

    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;

    @NotBlank(message = "学号不能为空")
    @Pattern(regexp = "^\\d{10,12}$", message = "学号格式不正确")
    private String studentId;

    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @NotBlank(message = "学院不能为空")
    private String college;

    @NotBlank(message = "年级不能为空")
    private String grade;

    private Integer userType = 1; // 默认学生
}
