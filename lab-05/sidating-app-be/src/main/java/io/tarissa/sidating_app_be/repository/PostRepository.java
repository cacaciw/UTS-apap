package io.tarissa.sidating_app_be.repository;

import io.tarissa.sidating_app_be.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

public interface PostRepository extends JpaRepository<Post, UUID> {
    List<Post> findByUserProfileId(UUID userProfileId);
    List<Post> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    List<Post> findByUserProfileIdAndCreatedAtBetween(UUID userProfileId, LocalDateTime start, LocalDateTime end);
    }
