package com.jeanbatista.sentinel.controllers;

import com.jeanbatista.sentinel.controllers.docs.UserControllerDocs;
import com.jeanbatista.sentinel.dto.request.UserPasswordUpdateRequestDto;
import com.jeanbatista.sentinel.dto.request.UserProfileUpdateRequestDto;
import com.jeanbatista.sentinel.dto.request.UserUsernameUpdateRequestDto;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.dto.response.UserInfoResponseDto;
import com.jeanbatista.sentinel.security.details.CustomUserDetails;
import com.jeanbatista.sentinel.services.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Usuário", description = "Endpoints para gerenciamento do perfil do usuário autenticado")
public class UserController implements UserControllerDocs {

    @Autowired
    private UserService service;

    @GetMapping("/me")
    @Override
    public ResponseEntity<UserInfoResponseDto> getMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        UserInfoResponseDto profile = service.findById(userDetails.getId());
        return ResponseEntity.ok(profile);
    }

    @PutMapping("/me")
    @Override
    public ResponseEntity<UserInfoResponseDto> updateProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody @Valid UserProfileUpdateRequestDto userProfileUpdateRequestDto) {
        UserInfoResponseDto userInfoResponseDto = service.update(userDetails.getId(), userProfileUpdateRequestDto);
        return ResponseEntity.ok(userInfoResponseDto);
    }

    @PatchMapping("/me/password")
    @Override
    public ResponseEntity<Void> updatePassword(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody @Valid UserPasswordUpdateRequestDto userPasswordUpdateRequestDto
            ) {
        service.updatePassword(userDetails.getId(), userPasswordUpdateRequestDto);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/me/email")
    @Override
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