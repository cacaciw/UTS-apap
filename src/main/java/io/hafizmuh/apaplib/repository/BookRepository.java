package io.hafizmuh.apaplib.repository;

import io.hafizmuh.apaplib.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookRepository extends JpaRepository<Book, UUID> {

    // #7 Bonus
    @Query("""
        SELECT b FROM Book b 
        """)
    List<Book> searchByKeyword(@Param("keyword") String keyword);

    List<Book> findAllByDeletedAtIsNull();

    Optional<Book> findByIdAndDeletedAtIsNull(UUID id);

    List<Book> findByRackIdAndDeletedAtIsNull(UUID rackId);

    List<Book> findByRackRoomIdAndDeletedAtIsNull(UUID roomId);
    List<Book> findByRack_Id(UUID rackId);

}
