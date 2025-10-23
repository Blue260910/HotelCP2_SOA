-- Migration V2: Create rooms table
CREATE TABLE rooms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(10) NOT NULL UNIQUE,
    type VARCHAR(20) NOT NULL,
    capacity INT NOT NULL,
    price_per_night DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    CONSTRAINT chk_type CHECK (type IN ('STANDARD', 'DELUXE', 'SUITE')),
    CONSTRAINT chk_status CHECK (status IN ('ATIVO', 'INATIVO')),
    CONSTRAINT chk_capacity CHECK (capacity > 0),
    CONSTRAINT chk_price CHECK (price_per_night > 0)
);

CREATE INDEX idx_rooms_number ON rooms(room_number);
CREATE INDEX idx_rooms_status ON rooms(status);
