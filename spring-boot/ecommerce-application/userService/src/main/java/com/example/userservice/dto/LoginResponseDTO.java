package com.example.userservice.dto;

import lombok.Data;

@Data
public class LoginResponseDTO {

    private String username;

    private String id;

    private String email;

    private String name;

    private String token;
}