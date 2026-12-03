ALTER TABLE coworking_rooms
    ADD COLUMN sunglasses_allowed BOOLEAN NOT NULL DEFAULT TRUE;

UPDATE coworking_rooms
SET sunglasses_allowed = FALSE
WHERE name = 'Ipê';

ALTER TABLE coworking_reservations
    ADD COLUMN sunglasses_requested BOOLEAN NOT NULL DEFAULT FALSE;
