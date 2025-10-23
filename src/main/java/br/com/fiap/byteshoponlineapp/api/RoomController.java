package br.com.fiap.byteshoponlineapp.api;

import br.com.fiap.byteshoponlineapp.api.dto.RoomRequest;
import br.com.fiap.byteshoponlineapp.api.dto.RoomResponse;
import br.com.fiap.byteshoponlineapp.domain.RoomStatus;
import br.com.fiap.byteshoponlineapp.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@Tag(name = "Rooms", description = "API para gerenciamento de quartos")
public class RoomController {
    
    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping
    @Operation(summary = "Criar novo quarto", description = "Cadastra um novo quarto no sistema")
    public ResponseEntity<RoomResponse> createRoom(@Valid @RequestBody RoomRequest request) {
        RoomResponse response = roomService.createRoom(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar quarto por ID", description = "Retorna os dados de um quarto específico")
    public ResponseEntity<RoomResponse> getRoomById(@PathVariable Long id) {
        RoomResponse response = roomService.getRoomById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Listar todos os quartos", description = "Retorna uma lista com todos os quartos cadastrados")
    public ResponseEntity<List<RoomResponse>> getAllRooms(
            @RequestParam(required = false) RoomStatus status) {
        if (status != null) {
            List<RoomResponse> rooms = roomService.getRoomsByStatus(status);
            return ResponseEntity.ok(rooms);
        }
        List<RoomResponse> rooms = roomService.getAllRooms();
        return ResponseEntity.ok(rooms);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar quarto", description = "Atualiza os dados de um quarto existente")
    public ResponseEntity<RoomResponse> updateRoom(
            @PathVariable Long id,
            @Valid @RequestBody RoomRequest request) {
        RoomResponse response = roomService.updateRoom(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Excluir quarto", 
        description = "Remove um quarto do sistema. IMPORTANTE: Não é possível excluir quartos que possuem reservas " +
                      "(para manter integridade do histórico). Neste caso, defina o status como INATIVO."
    )
    public ResponseEntity<Void> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return ResponseEntity.noContent().build();
    }
    
    @PatchMapping("/{id}/status")
    @Operation(
        summary = "Alterar status do quarto",
        description = "Altera apenas o status do quarto (ATIVO/INATIVO). Use INATIVO para desabilitar quartos sem excluir o histórico."
    )
    public ResponseEntity<RoomResponse> updateRoomStatus(
            @PathVariable Long id,
            @RequestParam RoomStatus status) {
        RoomResponse response = roomService.updateRoomStatus(id, status);
        return ResponseEntity.ok(response);
    }
}
