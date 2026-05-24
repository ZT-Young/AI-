package com.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;

/**
 * 登录请求DTO
 */
@Data
public class LoginDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String username;

    private String password;

    /**
     * 登录类型:1用户名密码,2手机验证码,3微信
     */
    private Integer loginType = 1;

    private String phone;

    private String verifyCode;

    private String wxCode;
}
