package com.jeanbatista.sentinel.controllers;

import com.jeanbatista.sentinel.controllers.docs.AdminControllerDocs;
import com.jeanbatista.sentinel.dto.response.UserInfoResponseDto;
import com.jeanbatista.sentinel.services.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "Admin", description = "Endpoints para gerenciamento de usuários")
public class AdminController implements AdminControllerDocs {

    @Autowired
    private UserService userService;

    @GetMapping("/users")
    @Override
    public ResponseEntity<Page<UserInfoResponseDto>> findAllUsers(
            @RequestParam(required = false) Boolean active,
            @PageableDefault(page = 0, size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(userService.findAll(active, pageable));
    }

    @GetMapping("/users/{id}")
    @Override
    public ResponseEntity<UserInfoResponseDto> findUserById(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    @GetMapping("/users/username/{username}")
    @Override
    public ResponseEntity<UserInfoResponseDto> findUserByUsername(@PathVariable String username) {
        return ResponseEntity.ok(userService.findByUsername(username));
    }

    @PatchMapping("/users/{id}/promote")
    @Override
    public ResponseEntity<Void> promote(@PathVariable UUID id) {
        userService.promote(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/users/{id}/demote")
    @Override
    public ResponseEntity<Void> demote(@PathVariable UUID id) {
        userService.demote(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/users/{id}/deactivate")
    @Override
    public ResponseEntity<Void> deactivate(@PathVariable UUID id) {
        userService.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/users/{id}/reactivate")
    @Override
    public ResponseEntity<Void> reactivate(@PathVariable UUID id) {
        userService.reactivate(id);
        return ResponseEntity.noContent().build();
    }

}