package com.jeanbatista.sentinel.mocks;

import com.jeanbatista.sentinel.domain.enums.UserRole;
import com.jeanbatista.sentinel.domain.model.Chat;
import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.dto.request.UserCredentialsRequestDto;
import com.jeanbatista.sentinel.dto.request.UserInfoRequestDto;
import com.jeanbatista.sentinel.dto.request.UserProfileUpdateRequestDto;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.dto.response.UserInfoResponseDto;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class UserMocks {

    public static User mockEntity(
            String firstName, String lastName, String birthDate, List<Chat> chats, String username,
            String password, boolean active, boolean nullId) {
        UUID id = nullId ? null : UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        Set<UserRole> roles = new HashSet<>(List.of(UserRole.ROLE_ADMIN, UserRole.ROLE_USER));
        return User.builder()
                .id(id)
                .firstName(firstName)
                .lastName(lastName)
                .birthDate(LocalDate.parse(birthDate))
                .chats(chats)
                .username(username)
                .password(password)
                .active(active)
                .createdAt(now)
                .roles(roles)
                .build();
    }

    public static UserCredentialsRequestDto mockRequestDto(String username, String password) {
        return new UserCredentialsRequestDto(username, password);
    }

    public static UserInfoRequestDto mockRequestDto(
            String firstName, String lastName, String birthDate, String username, String password) {
        LocalDate localDate = birthDate.isBlank() ? null : LocalDate.parse(birthDate);
        return new UserInfoRequestDto(firstName, lastName, localDate, username, password);
    }

    public static UserProfileUpdateRequestDto mockRequestDto(
            String firstName, String lastName, String birthDate) {
        LocalDate localDate = birthDate.isBlank() ? null : LocalDate.parse(birthDate);
        return new UserProfileUpdateRequestDto(firstName, lastName, localDate);
    }

    public static UserAuthInfoResponseDto mockResponseDto(String fullName, String username, boolean nullId) {
        UUID id = nullId ? null : UUID.randomUUID();
        Set<UserRole> roles = new HashSet<>(List.of(UserRole.ROLE_ADMIN, UserRole.ROLE_USER));
        String token = generateRandomToken(username);
        return new UserAuthInfoResponseDto(id, fullName, username, roles, token);
    }

    public static UserInfoResponseDto mockResponseDto(String fullName, String username, String birthDate,
                                                      boolean active, boolean nullId) {
        UUID id = nullId ? null : UUID.randomUUID();
        Set<UserRole> roles = new HashSet<>(List.of(UserRole.ROLE_ADMIN, UserRole.ROLE_USER));
        LocalDateTime createdAt = LocalDateTime.now();
        return new UserInfoResponseDto(id, fullName, username, LocalDate.parse(birthDate), roles, createdAt, active);
    }

    public static String generateRandomToken(String username) {
        String user = username != null ? username : "usuario_teste";
        long iat = Instant.now().getEpochSecond();
        long exp = Instant.now().plusSeconds(3600).getEpochSecond(); // Expira em 1 hora

        // 1. O Header padrão de um JWT
        String header = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";

        // 2. O Payload com os dados do usuário e expiração
        String payload = String.format("{\"sub\":\"%s\",\"iat\":%d,\"exp\":%d}", user, iat, exp);

        // 3. Uma assinatura aleatória (Como é para teste, não precisa de criptografia real)
        String fakeSignature = UUID.randomUUID().toString();

        // Codificamos tudo em Base64Url (sem padding, que é o padrão do JWT)
        Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();

        String encodedHeader = encoder.encodeToString(header.getBytes());
        String encodedPayload = encoder.encodeToString(payload.getBytes());
        String encodedSignature = encoder.encodeToString(fakeSignature.getBytes());

        // Retornamos as 3 partes unidas por pontos
        return String.format("%s.%s.%s", encodedHeader, encodedPayload, encodedSignature);
    }


}
