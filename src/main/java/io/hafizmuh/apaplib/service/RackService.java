package io.hafizmuh.apaplib.service;

import io.hafizmuh.apaplib.dto.rack.RackRequestDto;
import io.hafizmuh.apaplib.dto.rack.RackResponseDto;
import java.util.List;
import java.util.UUID;

public interface RackService {
    RackResponseDto createRack(RackRequestDto requestDto);
    List<RackResponseDto> getAllRacks();
    RackResponseDto getRackById(UUID id);
    RackResponseDto updateRack(RackRequestDto requestDto, UUID id);
    void deleteRack(UUID id);
    List<RackResponseDto> getRacksByRoomId(UUID roomId);
    RackResponseDto updateRackCapacity(UUID rackId, Integer newCapacity);
}
