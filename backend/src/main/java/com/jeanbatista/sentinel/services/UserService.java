package com.jeanbatista.sentinel.services;

import com.jeanbatista.sentinel.domain.enums.UserRole;
import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
import com.jeanbatista.sentinel.dto.request.UserInfoRequestDto;
import com.jeanbatista.sentinel.dto.response.UserInfoResponseDto;
import com.jeanbatista.sentinel.exceptions.EmailAlreadyExistsException;
import com.jeanbatista.sentinel.exceptions.ResourceNotFoundException;
import com.jeanbatista.sentinel.mappers.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    @Autowired
    private UserRepository repository;

    @Autowired
    private UserMapper mapper;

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
                () -> new ResourceNotFoundException("User not found with id " + id)
        );
        return mapper.toInfoDto(entity);
    }

    public UserInfoResponseDto findByUsername(String username) {
        User entity = repository.findByUsername(username).orElseThrow(
                () -> new ResourceNotFoundException("User not found with username " + username)
        );
        return mapper.toInfoDto(entity);
    }

    public List<UserInfoResponseDto> findAll() {
        return repository.findAll().stream().map(mapper::toInfoDto).toList();
    }

    public List<UserInfoResponseDto> findAllActive() {
        return repository.findAllByActiveTrue().stream().map(mapper::toInfoDto).toList();
    }

    @Transactional
    public UserInfoResponseDto update(UUID id, UserInfoRequestDto userInfoRequestDto) {
        User entity = repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("User not found with id " + id)
        );
        update(entity, userInfoRequestDto);
        return mapper.toInfoDto(repository.save(entity));
    }

    @Transactional
    public void deactivate(UUID id) {
        User entity = repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("User not found with id " + id)
        );
        entity.setActive(false);
        repository.save(entity);
    }

    private void update(User entity, UserInfoRequestDto dto) {
        entity.setFirstName(dto.firstName());
        entity.setLastName(dto.lastName());
        entity.setBirthDate(dto.birthDate());
        entity.setPassword(passwordEncoder.encode(dto.password()));
    }

}
