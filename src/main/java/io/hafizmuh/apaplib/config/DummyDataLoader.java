package io.hafizmuh.apaplib.config;

import io.hafizmuh.apaplib.model.Book;
import io.hafizmuh.apaplib.model.Rack;
import io.hafizmuh.apaplib.model.Room;
import io.hafizmuh.apaplib.repository.BookRepository;
import io.hafizmuh.apaplib.repository.RackRepository;
import io.hafizmuh.apaplib.repository.RoomRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Component
public class DummyDataLoader {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private RackRepository rackRepository;

    @Autowired
    private BookRepository bookRepository;

    private final Random random = new Random();

    @PostConstruct
    @Transactional
    public void init() {
        if (roomRepository.count() > 0) {
            System.out.println("Dummy data sudah ada, skip inisialisasi.");
            return;
        }

        System.out.println("=== Mengisi dummy data Room, Rack, dan Book ===");

        // 1️⃣ Buat 5 Room
        List<Room> rooms = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Room room = new Room();
            room.setName("Room " + i);
            room.setFloor(i);
            room.setDescription("This is Room " + i + " located on floor " + i);
            rooms.add(room);
        }
        roomRepository.saveAll(rooms);

        // 2️⃣ Buat 15 Rack (3 per Room)
        List<Rack> racks = new ArrayList<>();
        int rackCounter = 1;
        for (Room room : rooms) {
            for (int j = 1; j <= 3; j++) {
                Rack rack = new Rack();
                rack.setCode("RACK-" + String.format("%03d", rackCounter++));
                rack.setCategory(switch (j) {
                    case 1 -> "Science";
                    case 2 -> "History";
                    default -> "Technology";
                });
                rack.setCapacity(20 + random.nextInt(30));
                rack.setRoom(room);
                racks.add(rack);
            }
        }
        rackRepository.saveAll(racks);

        List<Book> books = new ArrayList<>();

        List<String> categories = Arrays.asList(
                "Fiction",
                "Science",
                "History",
                "Technology",
                "Philosophy",
                "Art",
                "Education"
        );

        for (int k = 1; k <= 50; k++) {
            Rack randomRack = racks.get(random.nextInt(racks.size()));
            Book book = new Book();

            book.setTitle("Book " + k);

            // pilih kategori acak dari 7 kategori
            String randomCategory = categories.get(random.nextInt(categories.size()));
            book.setCategory(randomCategory);

            book.setPageCount(k + 100);
            book.setAuthor("Author " + (char) ('A' + random.nextInt(26)));
            book.setIsbn("ISBN-" + (100000 + k));

            int randomYear = 2005 + random.nextInt(2020 - 2005 + 1);
            int randomMonth = 1 + random.nextInt(12);
            int randomDay = 1 + random.nextInt(28);

            book.setPublishedYear(LocalDate.of(randomYear, randomMonth, randomDay));

            book.setAvailable(random.nextBoolean());
            book.setRack(randomRack);

            books.add(book);
        }

        bookRepository.saveAll(books);

        System.out.println("=== Dummy data berhasil diisi! ===");
    }
}
