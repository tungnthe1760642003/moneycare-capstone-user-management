package com.management.user.repository;

import com.management.user.model.AiPrompt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;
public interface AiPromptRepository extends JpaRepository<AiPrompt, UUID> {

    @Query("""
        SELECT p 
        FROM AiPrompt p
        LEFT JOIN FETCH p.intent i
        WHERE p.active = true
        ORDER BY p.code ASC
    """)
    List<AiPrompt> findActivePromptsWithIntent();

    @Query("""
        SELECT p 
        FROM AiPrompt p
        LEFT JOIN FETCH p.intent i
        ORDER BY p.code ASC
    """)
    List<AiPrompt> findAllPromptsWithIntent();
}
