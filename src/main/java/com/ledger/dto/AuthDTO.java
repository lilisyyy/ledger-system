package com.ledger.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

public class AuthDTO {
    @Data
    public static class Login {
        @NotBlank(message = "用户名不能为空")
        private String username;
        @NotBlank(message = "密码不能为空")
        private String password;
    }
    @Data
    public static class Register {
        @NotBlank @Size(min = 3, max = 30, message = "用户名长度3-30")
        private String username;
        @NotBlank @Size(min = 6, max = 40, message = "密码长度6-40")
        private String password;
        private String nickname;
    }
    @Data
    public static class Password {
        @NotBlank private String oldPassword;
        @NotBlank private String newPassword;
    }
}
