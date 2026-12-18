package com.example.userservice.controller;

import org.springframework.web.bind.annotation.*;

import com.example.userservice.dto.LoginRequestDTO;
import com.example.userservice.dto.LoginResponseDTO;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @GetMapping("/test")
    public String test() {
        return "Hello World";
    }

    @PostMapping("/signin")
    public LoginResponseDTO authenticateUser(
            @RequestBody @Valid LoginRequestDTO loginRequestDTO) {

        return null; // Temporary placeholder
    }

    // @PostMapping("/signup")
}