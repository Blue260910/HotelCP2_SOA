package br.com.fiap.byteshoponlineapp.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.fiap.byteshoponlineapp.api.dto.GuestRequest;
import br.com.fiap.byteshoponlineapp.api.dto.GuestResponse;
import br.com.fiap.byteshoponlineapp.domain.Guest;
import br.com.fiap.byteshoponlineapp.domain.GuestRepository;
import br.com.fiap.byteshoponlineapp.domain.exception.ResourceNotFoundException;
import br.com.fiap.byteshoponlineapp.domain.vo.DocumentoVO;
import br.com.fiap.byteshoponlineapp.domain.vo.EmailVO;
import br.com.fiap.byteshoponlineapp.domain.vo.PhoneVO;

@Service
public class GuestService {
    
    private final GuestRepository guestRepository;

    public GuestService(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    @Transactional
    public GuestResponse createGuest(GuestRequest request) {
        if (guestRepository.existsByDocument_Value(request.document())) {
            throw new IllegalArgumentException("Já existe um hóspede com este documento");
        }
        
        if (guestRepository.existsByEmail_Value(request.email())) {
            throw new IllegalArgumentException("Já existe um hóspede com este e-mail");
        }
        
        Guest guest = new Guest(
            request.fullName(),
            new DocumentoVO(request.document()),
            new EmailVO(request.email()),
            new PhoneVO(request.phone())
        );
        
        Guest savedGuest = guestRepository.save(guest);
        return toResponse(savedGuest);
    }

    @Transactional(readOnly = true)
    public GuestResponse getGuestById(Long id) {
        Guest guest = guestRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Hóspede não encontrado com ID: " + id));
        return toResponse(guest);
    }

    @Transactional(readOnly = true)
    public List<GuestResponse> getAllGuests() {
        return guestRepository.findAll().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Transactional
    public GuestResponse updateGuest(Long id, GuestRequest request) {
        Guest guest = guestRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Hóspede não encontrado com ID: " + id));
        
        // Verificar se documento já existe em outro hóspede
        if (!guest.getDocument().getValue().equals(request.document()) &&
            guestRepository.existsByDocument_Value(request.document())) {
            throw new IllegalArgumentException("Já existe um hóspede com este documento");
        }
        
        // Verificar se email já existe em outro hóspede
        if (!guest.getEmail().getValue().equals(request.email()) &&
            guestRepository.existsByEmail_Value(request.email())) {
            throw new IllegalArgumentException("Já existe um hóspede com este e-mail");
        }
        
        guest.setFullName(request.fullName());
        guest.setDocument(new DocumentoVO(request.document()));
        guest.setEmail(new EmailVO(request.email()));
        guest.setPhone(new PhoneVO(request.phone()));
        
        Guest updatedGuest = guestRepository.save(guest);
        return toResponse(updatedGuest);
    }

    @Transactional
    public void deleteGuest(Long id) {
        if (!guestRepository.existsById(id)) {
            throw new ResourceNotFoundException("Hóspede não encontrado com ID: " + id);
        }
        guestRepository.deleteById(id);
    }

    private GuestResponse toResponse(Guest guest) {
        return new GuestResponse(
            guest.getId(),
            guest.getFullName(),
            guest.getDocument().getValue(),
            guest.getEmail().getValue(),
            guest.getPhone().getPhone()
        );
    }
}
