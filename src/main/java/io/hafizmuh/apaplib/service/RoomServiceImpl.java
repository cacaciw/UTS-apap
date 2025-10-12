package io.hafizmuh.apaplib.service;

import io.hafizmuh.apaplib.dto.room.RoomRequestDto;
import io.hafizmuh.apaplib.dto.room.RoomResponseDto;
import io.hafizmuh.apaplib.model.Book;
import io.hafizmuh.apaplib.model.Rack;
import io.hafizmuh.apaplib.model.Room;
import io.hafizmuh.apaplib.repository.BookRepository;
import io.hafizmuh.apaplib.repository.RackRepository;
import io.hafizmuh.apaplib.repository.RoomRepository;
import io.hafizmuh.apaplib.restdto.LibraryResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;

    private final BookRepository bookRepository;

    private final RackRepository rackRepository;

    private RoomResponseDto roomToDto(Room room) {
        RoomResponseDto dto = new RoomResponseDto();
        dto.setId(room.getId());
        dto.setName(room.getName());
        dto.setFloor(room.getFloor());
        dto.setDescription(room.getDescription());
        dto.setRackCount(room.getRacks() != null ? room.getRacks().size() : 0);

        int bookCount = 0;
        if(room.getRacks() != null){
            for(Rack rack : room.getRacks()) {
                if(rack != null){
                    bookCount += rack.getBooks().size();
                }
            }
        }

        dto.setBookCount(bookCount);
        return dto;
    }

    @Override
    public RoomResponseDto createRoom(RoomRequestDto requestDto) {
        return null;
    }

    @Override
    public List<RoomResponseDto> getAllRooms() {
        List<Room> rooms= roomRepository.findAll();
        return rooms.stream().map(this::roomToDto).collect(Collectors.toList());
    
    }

    @Override
    public RoomResponseDto getRoomById(UUID id) {
        return null;
    }

    @Override
    public RoomResponseDto updateRoom(RoomRequestDto requestDto, UUID id) {
        return null;
    }

    @Override
    public void deleteRoom(UUID id) {

    }

    @Override
    public LibraryResponseDTO getLibraryStructure() {
        return null;
    }
}
