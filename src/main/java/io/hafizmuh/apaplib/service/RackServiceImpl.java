package io.hafizmuh.apaplib.service;

import io.hafizmuh.apaplib.dto.rack.RackRequestDto;
import io.hafizmuh.apaplib.dto.rack.RackResponseDto;
import io.hafizmuh.apaplib.dto.room.RoomResponseDto;
import io.hafizmuh.apaplib.model.Book;
import io.hafizmuh.apaplib.model.Rack;
import io.hafizmuh.apaplib.model.Room;
import io.hafizmuh.apaplib.repository.RackRepository;
import io.hafizmuh.apaplib.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RackServiceImpl implements RackService {

    private final RackRepository rackRepository;
    private final RoomRepository roomRepository;

    private RackResponseDto rackToDto(Rack rack) {
        RackResponseDto dto = new RackResponseDto();
        dto.setId(rack.getId());
        dto.setCode(rack.getCode());
        dto.setCategory(rack.getCategory());
        dto.setCapacity(rack.getCapacity());

        if (rack.getRoom() != null) {
            RoomResponseDto roomDto = new RoomResponseDto();
            roomDto.setId(rack.getRoom().getId());
            roomDto.setName(rack.getRoom().getName());
            roomDto.setDescription(rack.getRoom().getDescription());
            roomDto.setFloor(rack.getRoom().getFloor());
            dto.setRoom(roomDto);
        }

        dto.setBookCount(rack.getBooks() != null ? rack.getBooks().size() : 0);
        return dto;
    }

    @Override
    public RackResponseDto createRack(RackRequestDto requestDto) {
        return null;
    }

    @Override
    public List<RackResponseDto> getAllRacks() {
        List<Rack> racks= rackRepository.findAll();
        return racks.stream().map(this::rackToDto).collect(Collectors.toList());
    
    }

    @Override
    public RackResponseDto getRackById(UUID id) { //pake or else kalo dianya optional (narik itunya)
        Rack rack = rackRepository.findByIdAndDeletedAtIsNull(id).orElseThrow(() -> new RuntimeException("Rack not found"));
        return rackToDto(rack);
    }

    @Override
    public RackResponseDto updateRack(RackRequestDto requestDto, UUID id) {
        return null;
    }

    @Override
    public void deleteRack(UUID id) {

    }

    @Override
    public List<RackResponseDto> getRacksByRoomId(UUID roomId) {
        return List.of();
    }

    @Override
    public RackResponseDto updateRackCapacity(UUID rackId, Integer newCapacity) {
        return null;
    }
}
