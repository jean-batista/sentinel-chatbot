package com.jeanbatista.sentinel.services;

import com.jeanbatista.sentinel.domain.enums.UserRole;
import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
import com.jeanbatista.sentinel.dto.request.UserCredentialsRequestDto;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.exceptions.InvalidTokenException;
import com.jeanbatista.sentinel.exceptions.ResourceNotFoundException;
import com.jeanbatista.sentinel.security.CustomUserDetails;
import com.jeanbatista.sentinel.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    public UserAuthInfoResponseDto login(UserCredentialsRequestDto request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        CustomUserDetails principal = (CustomUserDetails) auth.getPrincipal();
        Set<UserRole> roles = principal.getAuthorities().stream()
                .map(authority -> UserRole.valueOf(authority.getAuthority()))
                .collect(Collectors.toSet());
        return jwtTokenProvider.createToken(
                principal.getId(),
                principal.getFullName(),
                principal.getUsername(),
                roles
        );
    }

    public UserAuthInfoResponseDto refreshToken(String token) {
        if(token == null) throw new InvalidTokenException("Token is null");
        if(!jwtTokenProvider.validateToken(token)) throw new InvalidTokenException("Invalid token");
        String username = jwtTokenProvider.getAuthentication(token).getName();
        User entity = userRepository.findByUsername(username).orElseThrow(
                () -> new ResourceNotFoundException("User not found")
        );
        if(!entity.getActive()) throw new BadCredentialsException("Deactivated user");
        return jwtTokenProvider.createToken(
                entity.getId(),
                entity.getFirstName() + " " + entity.getLastName(),
                entity.getUsername(),
                entity.getRoles()
        );
    }

    public boolean validateCurrentToken(String token) {
        return jwtTokenProvider.validateToken(token);
    }
}
