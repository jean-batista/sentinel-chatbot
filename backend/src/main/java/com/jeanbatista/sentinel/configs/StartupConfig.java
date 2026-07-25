package com.jeanbatista.sentinel.configs;

import com.jeanbatista.sentinel.domain.enums.UserRole;
import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumSet;

@Configuration
public class StartupConfig implements CommandLineRunner {

    public UserRepository userRepository;
    public PasswordEncoder passwordEncoder;

    public StartupConfig(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private static final Logger logger = LoggerFactory.getLogger(StartupConfig.class);

    @Value("${root.username}")
    private String rootUsername;

    @Value("${root.password}")
    private String rootPassword;

    @Override
    public void run(String... args) throws Exception {
        long superAdminCount = userRepository.countByActiveAndRoles(true, UserRole.ROLE_SUPER_ADMIN);

        if(superAdminCount == 0) {

            logger.info("Nenhum SUPER_ADMIN encontrado, criando usuário root");

            String emailRegex = "^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
            if (rootUsername == null || !rootUsername.matches(emailRegex)) {
                throw new IllegalArgumentException("O e-mail de root configurado é inválido");
            }

            if(rootPassword == null || rootPassword.length() < 8) {
                throw new IllegalArgumentException("A senha de root no .env deve ter pelo menos 8 caracteres");
            }

            User rootSuperAdmin = new User(
                    null,
                    "Root",
                    "Admin",
                    LocalDate.now(),
                    new ArrayList<>(),
                    rootUsername,
                    passwordEncoder.encode(rootPassword),
                    true,
                    LocalDateTime.now(),
                    EnumSet.of(UserRole.ROLE_USER, UserRole.ROLE_ADMIN, UserRole.ROLE_SUPER_ADMIN)
            );
            userRepository.save(rootSuperAdmin);

            logger.info("Usuário root criado com sucesso");
        }
    }

}
