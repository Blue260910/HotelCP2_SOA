package br.com.fiap.byteshoponlineapp.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.fiap.byteshoponlineapp.api.dto.RoomRequest;
import br.com.fiap.byteshoponlineapp.api.dto.RoomResponse;
import br.com.fiap.byteshoponlineapp.domain.Room;
import br.com.fiap.byteshoponlineapp.domain.RoomRepository;
import br.com.fiap.byteshoponlineapp.domain.RoomStatus;
import br.com.fiap.byteshoponlineapp.domain.exception.ResourceNotFoundException;
import br.com.fiap.byteshoponlineapp.domain.exception.RoomHasReservationsException;

@Service
public class RoomService {
    
    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Transactional
    public RoomResponse createRoom(RoomRequest request) {
        if (roomRepository.existsByRoomNumber(request.roomNumber())) {
            throw new IllegalArgumentException("Já existe um quarto com este número");
        }
        
        Room room = new Room(
            request.roomNumber(),
            request.type(),
            request.capacity(),
            request.pricePerNight(),
            request.status()
        );
        
        Room savedRoom = roomRepository.save(room);
        return toResponse(savedRoom);
    }

    @Transactional(readOnly = true)
    public RoomResponse getRoomById(Long id) {
        Room room = roomRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Quarto não encontrado com ID: " + id));
        return toResponse(room);
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> getAllRooms() {
        return roomRepository.findAll().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> getRoomsByStatus(RoomStatus status) {
        return roomRepository.findByStatus(status).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Transactional
    public RoomResponse updateRoom(Long id, RoomRequest request) {
        Room room = roomRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Quarto não encontrado com ID: " + id));
        
        // Verificar se número do quarto já existe em outro quarto
        if (!room.getRoomNumber().equals(request.roomNumber()) &&
            roomRepository.existsByRoomNumber(request.roomNumber())) {
            throw new IllegalArgumentException("Já existe um quarto com este número");
        }
        
        room.setRoomNumber(request.roomNumber());
        room.setType(request.type());
        room.setCapacity(request.capacity());
        room.setPricePerNight(request.pricePerNight());
        room.setStatus(request.status());
        
        Room updatedRoom = roomRepository.save(room);
        return toResponse(updatedRoom);
    }

    @Transactional
    public void deleteRoom(Long id) {
        if (!roomRepository.existsById(id)) {
            throw new ResourceNotFoundException("Quarto não encontrado com ID: " + id);
        }
        
        // Verificar se há reservas ativas primeiro
        if (roomRepository.hasActiveReservations(id)) {
            throw new RoomHasReservationsException(
                "Não é possível excluir o quarto pois existem reservas ativas (CREATED ou CHECKED_IN). " +
                "Cancele ou finalize as reservas primeiro, ou defina o status do quarto como INATIVO."
            );
        }
        
        // Verificar se há qualquer reserva (histórico)
        if (roomRepository.hasAnyReservations(id)) {
            throw new RoomHasReservationsException(
                "Não é possível excluir o quarto pois existem reservas no histórico. " +
                "Para manter a integridade dos dados históricos, defina o status do quarto como INATIVO ao invés de excluí-lo."
            );
        }
        
        roomRepository.deleteById(id);
    }
    
    @Transactional
    public RoomResponse updateRoomStatus(Long id, RoomStatus status) {
        Room room = roomRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Quarto não encontrado com ID: " + id));
        
        room.setStatus(status);
        Room updatedRoom = roomRepository.save(room);
        return toResponse(updatedRoom);
    }

    private RoomResponse toResponse(Room room) {
        return new RoomResponse(
            room.getId(),
            room.getRoomNumber(),
            room.getType(),
            room.getCapacity(),
            room.getPricePerNight(),
            room.getStatus()
        );
    }
}
