package com.jeanbatista.sentinel.controllers;

import com.jeanbatista.sentinel.dto.request.UserPasswordUpdateRequestDto;
import com.jeanbatista.sentinel.dto.request.UserProfileUpdateRequestDto;
import com.jeanbatista.sentinel.dto.request.UserUsernameUpdateRequestDto;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.dto.response.UserInfoResponseDto;
import com.jeanbatista.sentinel.security.CustomUserDetails;
import com.jeanbatista.sentinel.services.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @Autowired
    private UserService service;

    @GetMapping("/me")
    public ResponseEntity<UserInfoResponseDto> getMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        UserInfoResponseDto profile = service.findById(userDetails.getId());
        return ResponseEntity.ok(profile);
    }

    @PutMapping("/me")
    public ResponseEntity<UserInfoResponseDto> updateProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody @Valid UserProfileUpdateRequestDto userProfileUpdateRequestDto) {
        UserInfoResponseDto userInfoResponseDto = service.update(userDetails.getId(), userProfileUpdateRequestDto);
        return ResponseEntity.ok(userInfoResponseDto);
    }

    @PatchMapping("/me/password")
    public ResponseEntity<Void> updatePassword(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody @Valid UserPasswordUpdateRequestDto userPasswordUpdateRequestDto
            ) {
        service.updatePassword(userDetails.getId(), userPasswordUpdateRequestDto);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/me/email")
    public ResponseEntity<UserAuthInfoResponseDto> updateUsername(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody @Valid UserUsernameUpdateRequestDto userUsernameUpdateRequestDto
            ) {
        UserAuthInfoResponseDto userAuthInfoResponseDto = service.updateUsername(
                userDetails.getId(),
                userUsernameUpdateRequestDto
        );
        return ResponseEntity.ok(userAuthInfoResponseDto);
    }

}
