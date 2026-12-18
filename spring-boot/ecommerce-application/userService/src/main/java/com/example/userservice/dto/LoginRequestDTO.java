package com.example.userservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LoginRequestDTO {

    @NotNull(message = "Provide Email or Username")
    private String userNameOrEmail;

    @NotNull(message = "Provide Correct Password")
    private String password;
}
