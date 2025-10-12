package io.tarissa.sidating_app_be.repository;

import io.tarissa.sidating_app_be.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, UUID> {
    List<Post> findAllByDeletedAtIsNull();
    Optional<Post> findByIdAndDeletedAtIsNull(UUID id);
}
