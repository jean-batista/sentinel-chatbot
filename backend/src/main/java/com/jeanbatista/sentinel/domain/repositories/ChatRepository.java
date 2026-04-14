package com.jeanbatista.sentinel.domain.repositories;

import com.jeanbatista.sentinel.domain.model.Chat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChatRepository extends JpaRepository<Chat, UUID> {

    List<Chat> findAllByUserIdOrderByCreatedAtDesc(UUID userId);
    List<Chat> findAllByUserIdAndActiveTrueOrderByCreatedAtDesc(UUID userId);

}
