package com.jeanbatista.sentinel.services;

import com.jeanbatista.sentinel.domain.enums.UserRole;
import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
import com.jeanbatista.sentinel.dto.request.UserCredentialsRequestDto;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.exceptions.InactiveUserException;
import com.jeanbatista.sentinel.exceptions.UnauthorizedUserException;
import com.jeanbatista.sentinel.exceptions.InvalidTokenException;
import com.jeanbatista.sentinel.exceptions.ResourceNotFoundException;
import com.jeanbatista.sentinel.security.CustomUserDetails;
import com.jeanbatista.sentinel.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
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
        Authentication auth = authenticateUser(request.username(), request.password());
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
        if(token == null) throw new InvalidTokenException("O token não pode ser nulo");
        if(!validateCurrentToken(token)) throw new InvalidTokenException("Token inválido");
        return jwtTokenProvider.refreshToken(token);
    }

    private Authentication authenticateUser(String username, String password) {
        try {
            return authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );
        } catch (DisabledException e) {
            // O Spring lança esta exceção se user.getActive() == false
            throw new UnauthorizedUserException("Usuário inativo");

        } catch (BadCredentialsException e) {
            // O Spring lança esta exceção se a senha estiver errada ou o usuário não existir
            throw new UnauthorizedUserException("Usuário ou senha inválidos");

        } catch (AuthenticationException e) {
            // Captura qualquer outro erro de segurança que possa ocorrer
            throw new UnauthorizedUserException("Falha na autenticação");
        }
    }

    private boolean validateCurrentToken(String token) {
        String tokenWithoutBearer = getCleanToken(token);
        if (!jwtTokenProvider.validateToken(tokenWithoutBearer)) return false;
        String username = jwtTokenProvider.getAuthentication(tokenWithoutBearer).getName();
        User entity = userRepository.findByUsername(username).orElseThrow(
                () -> new ResourceNotFoundException("Usuário não encontrado " + username)
        );
        if (!entity.getActive()) throw new UnauthorizedUserException("Usuário inativo");
        return true;
    }

    private String getCleanToken(String token) {
        if(!token.contains("Bearer ")) throw new InvalidTokenException("Token inválido");
        return token.substring("Bearer ".length());
    }
}
