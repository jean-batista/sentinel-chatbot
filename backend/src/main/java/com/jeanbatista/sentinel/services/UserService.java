package com.jeanbatista.sentinel.services;

import com.jeanbatista.sentinel.domain.enums.UserRole;
import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
import com.jeanbatista.sentinel.dto.request.UserInfoRequestDto;
import com.jeanbatista.sentinel.dto.request.UserPasswordUpdateRequestDto;
import com.jeanbatista.sentinel.dto.request.UserProfileUpdateRequestDto;
import com.jeanbatista.sentinel.dto.request.UserUsernameUpdateRequestDto;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.dto.response.UserInfoResponseDto;
import com.jeanbatista.sentinel.exceptions.*;
import com.jeanbatista.sentinel.mappers.UserMapper;
import com.jeanbatista.sentinel.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class UserService {

    @Autowired
    private UserRepository repository;

    @Autowired
    private UserMapper mapper;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public UserInfoResponseDto save(UserInfoRequestDto userInfoRequestDto) {
        Optional<User> optional = repository.findByUsername(userInfoRequestDto.username());
        if(optional.isPresent()) {
            throw new EmailAlreadyExistsException("Email já utilizado, por favor utilize um email válido");
        }
        User entity = mapper.toEntity(userInfoRequestDto);
        entity.setPassword(passwordEncoder.encode(entity.getPassword()));
        entity.setActive(true);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setRoles(new HashSet<>(List.of(UserRole.ROLE_USER)));
        return mapper.toInfoDto(repository.save(entity));
    }

    public UserInfoResponseDto findById(UUID id) {
        User entity = repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Usuário não encontrado com o id " + id)
        );
        return mapper.toInfoDto(entity);
    }

    public UserInfoResponseDto findByUsername(String username) {
        User entity = repository.findByUsername(username).orElseThrow(
                () -> new ResourceNotFoundException("Usuário não encontrado com o email " + username)
        );
        return mapper.toInfoDto(entity);
    }

    public Page<UserInfoResponseDto> findAll(Boolean active, Pageable pageable) {
        Page<User> page = null;

        if (active == null) page = repository.findAll(pageable);
        if(active != null) page = repository.findAllByActive(active, pageable);

        return page.map(mapper::toInfoDto);
    }

    @Transactional
    public UserInfoResponseDto update(UUID id, UserProfileUpdateRequestDto userProfileUpdateRequestDto) {
        User entity = repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Usuário não encontrado com o id " + id)
        );
        update(entity, userProfileUpdateRequestDto);
        return mapper.toInfoDto(repository.save(entity));
    }

    @Transactional
    public void updatePassword(UUID id, UserPasswordUpdateRequestDto userPasswordUpdateRequestDto) {
        User entity = repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Usuário não encontrado com o id " + id)
        );
        if (!passwordEncoder.matches(userPasswordUpdateRequestDto.oldPassword(), entity.getPassword())) {
            throw new BusinessException("A senha atual está incorreta.");
        }
        if (passwordEncoder.matches(userPasswordUpdateRequestDto.newPassword(), entity.getPassword())) {
            throw new BusinessException("A nova senha não pode ser igual à senha atual.");
        }
        entity.setPassword(passwordEncoder.encode(userPasswordUpdateRequestDto.newPassword()));
        repository.save(entity);
    }

    @Transactional
    public UserAuthInfoResponseDto updateUsername(UUID id, UserUsernameUpdateRequestDto userUsernameUpdateRequestDto) {
        User entity = repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Usuário não encontrado com o id " + id)
        );
        if(entity.getUsername().equals(userUsernameUpdateRequestDto.username())) {
            throw new BusinessException("Não é possível alterar para o mesmo email");
        }
        entity.setUsername(userUsernameUpdateRequestDto.username());
        repository.save(entity);
        return jwtTokenProvider.createToken(
                entity.getId(),
                entity.getFirstName() + " " + entity.getLastName(),
                entity.getUsername(),
                entity.getRoles()
        );
    }

    @Transactional
    public void deactivate(UUID id) {
        User entity = repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Usuário não encontrado com o id " + id)
        );

        if(!entity.getActive()) throw new BusinessInactiveUserException("Usuário já desativado");

        entity.setActive(false);
        repository.save(entity);
    }

    @Transactional
    public void reactivate(UUID id) {
        User entity = repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Usuário não encontrado com o id " + id)
        );

        if(entity.getActive()) throw new BusinessInactiveUserException("Usuário já ativo");

        entity.setActive(true);
        repository.save(entity);
    }



    @Transactional
    public void promote(UUID id) {
        User entity = repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Usuário não encontrado com o id " + id)
        );

        if(!entity.getActive()) {
            throw new BusinessInactiveUserException("Não é possível promover um usuário inativo");
        }

        if(entity.getRoles().contains(UserRole.ROLE_SUPER_ADMIN)) {
            throw new BusinessException("Este usuário já possui o nível mais alto de acesso e não pode ser promovido");
        }

        if(entity.getRoles().contains(UserRole.ROLE_ADMIN)) {
            entity.getRoles().add(UserRole.ROLE_SUPER_ADMIN);
        }

        entity.getRoles().add(UserRole.ROLE_ADMIN);
        repository.save(entity);
    }

    @Transactional
    public void demote(UUID userId) {
        User entity = repository.findById(userId).orElseThrow(
                () -> new ResourceNotFoundException("Usuário não encontrado com o id " + userId)
        );

        if(!entity.getActive()) {
            throw new BusinessInactiveUserException("Não é possível rebaixar um usuário inativo");
        }

        if(!entity.getRoles().contains(UserRole.ROLE_ADMIN)) {
            throw new BusinessException("Este usuário já possui o nível mais baixo de acesso e não pode ser rebaixado");
        }

        if(!entity.getRoles().contains(UserRole.ROLE_SUPER_ADMIN)) {
            entity.getRoles().remove(UserRole.ROLE_ADMIN);
        }

        if(entity.getRoles().contains(UserRole.ROLE_SUPER_ADMIN)) {
            long activeSuperAdmins = repository.countByActiveAndRoles(true, UserRole.ROLE_SUPER_ADMIN);

            if(activeSuperAdmins <= 1) {
                throw new BusinessException("O sistema deve ter pelo menos um Super Administrador ativo");
            }

            entity.getRoles().remove(UserRole.ROLE_SUPER_ADMIN);
        }

        repository.save(entity);
    }

    private void update(User entity, UserProfileUpdateRequestDto dto) {
        entity.setFirstName(dto.firstName());
        entity.setLastName(dto.lastName());
        entity.setBirthDate(dto.birthDate());
    }

}
