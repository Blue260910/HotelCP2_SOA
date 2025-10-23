-- Migration V3: Create reservations table
CREATE TABLE reservations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    guest_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    expected_check_in_date DATE NOT NULL,
    expected_check_out_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    estimated_value DECIMAL(10, 2),
    final_value DECIMAL(10, 2),
    actual_check_in_date_time TIMESTAMP,
    actual_check_out_date_time TIMESTAMP,
    number_of_guests INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reservation_guest FOREIGN KEY (guest_id) REFERENCES guests(id),
    CONSTRAINT fk_reservation_room FOREIGN KEY (room_id) REFERENCES rooms(id),
    CONSTRAINT chk_reservation_status CHECK (status IN ('CREATED', 'CHECKED_IN', 'CHECKED_OUT', 'CANCELED')),
    CONSTRAINT chk_dates CHECK (expected_check_out_date > expected_check_in_date),
    CONSTRAINT chk_number_of_guests CHECK (number_of_guests > 0)
);

CREATE INDEX idx_reservations_guest ON reservations(guest_id);
CREATE INDEX idx_reservations_room ON reservations(room_id);
CREATE INDEX idx_reservations_status ON reservations(status);
CREATE INDEX idx_reservations_dates ON reservations(expected_check_in_date, expected_check_out_date);
