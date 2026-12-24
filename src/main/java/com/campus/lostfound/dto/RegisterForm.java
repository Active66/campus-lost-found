package com.campus.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterForm {

    @NotBlank(message = "{validation.username.notblank}")
    @Size(min = 3, max = 30, message = "{validation.username.size}")
    @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "{validation.username.pattern}")
    private String username;

    @NotBlank(message = "{validation.password.notblank}")
    @Size(min = 6, max = 40, message = "{validation.password.size}")
    private String password;

    @Size(max = 30, message = "{validation.displayName.size}")
    private String displayName;
}
