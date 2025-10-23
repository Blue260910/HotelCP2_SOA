package br.com.fiap.byteshoponlineapp.domain.exception;

public class RoomHasReservationsException extends RuntimeException {
    public RoomHasReservationsException(String message) {
        super(message);
    }
}
