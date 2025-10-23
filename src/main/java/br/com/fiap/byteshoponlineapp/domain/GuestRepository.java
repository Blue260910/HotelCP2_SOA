package br.com.fiap.byteshoponlineapp.domain;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GuestRepository extends JpaRepository<Guest, Long> {
    Optional<Guest> findByDocument_Value(String document);
    Optional<Guest> findByEmail_Value(String email);
    boolean existsByDocument_Value(String document);
    boolean existsByEmail_Value(String email);
}
