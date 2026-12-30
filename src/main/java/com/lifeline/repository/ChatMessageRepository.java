package com.lifeline.repository;

import com.lifeline.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByUserIdOrderByCreatedAtAscIdAsc(Long userId);
    void deleteByUserId(Long userId);
}
