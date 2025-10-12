package io.hafizmuh.apaplib.repository;

import io.hafizmuh.apaplib.model.Rack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RackRepository extends JpaRepository<Rack, UUID> {
    List<Rack> findByRoomId(UUID roomId);

    List<Rack> findAllByDeletedAtIsNull();

    Optional<Rack> findByIdAndDeletedAtIsNull(UUID id);

    List<Rack> findByRoomIdAndDeletedAtIsNull(UUID roomId);
}
