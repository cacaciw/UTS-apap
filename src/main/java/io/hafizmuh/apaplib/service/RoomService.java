package io.hafizmuh.apaplib.service;

import io.hafizmuh.apaplib.dto.room.RoomRequestDto;
import io.hafizmuh.apaplib.dto.room.RoomResponseDto;
import io.hafizmuh.apaplib.restdto.LibraryResponseDTO;

import java.util.List;
import java.util.UUID;

public interface RoomService {
    RoomResponseDto createRoom(RoomRequestDto requestDto);
    List<RoomResponseDto> getAllRooms();
    RoomResponseDto getRoomById(UUID id);
    RoomResponseDto updateRoom(RoomRequestDto requestDto, UUID id);
    void deleteRoom(UUID id);
    LibraryResponseDTO getLibraryStructure();
}
