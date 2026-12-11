CREATE INDEX IF NOT EXISTS idx_booking_room_id ON "Booking" ("room_id");

CREATE INDEX IF NOT EXISTS idx_booking_start_time ON "Booking" ("start_time");

CREATE INDEX IF NOT EXISTS idx_equipment_room_id ON "Equipment" ("room_id")
