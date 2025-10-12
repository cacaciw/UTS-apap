package io.tarissa.sidating_app_be.repository;


import io.tarissa.sidating_app_be.model.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, UUID> {
    List<UserProfile> findAllByDeletedAtIsNull();
    Optional<UserProfile> findByIdAndDeletedAtIsNull(UUID id);
    List<UserProfile> findAllByDeletedAtIsNullAndNameContainingIgnoreCase(String name);
} 