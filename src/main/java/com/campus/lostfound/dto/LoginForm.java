package com.campus.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginForm {

    @NotBlank(message = "{validation.username.notblank}")
    private String username;

    @NotBlank(message = "{validation.password.notblank}")
    private String password;

    /** 登录成功后回跳地址 */
    private String next;
}
