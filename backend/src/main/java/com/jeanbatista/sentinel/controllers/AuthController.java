package com.jeanbatista.sentinel.controllers;

import com.jeanbatista.sentinel.dto.request.UserCredentialsRequestDto;
import com.jeanbatista.sentinel.dto.request.UserInfoRequestDto;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.dto.response.UserInfoResponseDto;
import com.jeanbatista.sentinel.services.AuthService;
import com.jeanbatista.sentinel.services.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<UserAuthInfoResponseDto> login(@RequestBody @Valid UserCredentialsRequestDto credentials) {
        UserAuthInfoResponseDto response = authService.login(credentials);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<UserInfoResponseDto> register(@RequestBody @Valid UserInfoRequestDto userInfo) {
        UserInfoResponseDto response = userService.save(userInfo);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<UserAuthInfoResponseDto> refreshToken(@RequestHeader("Authorization") String token) {
        UserAuthInfoResponseDto response = authService.refreshToken(token);
        return ResponseEntity.ok(response);
    }
}