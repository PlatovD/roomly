CREATE TABLE IF NOT EXISTS "Room" (
    "id" uuid PRIMARY KEY,
    "name" text,
    "capacity" integer,
    "floor" integer
);

CREATE TABLE IF NOT EXISTS "User" (
    "id" uuid PRIMARY KEY,
    "full_name" text,
    "email" text,
    "department" text
);

CREATE TABLE IF NOT EXISTS "Equipment" (
    "id" uuid PRIMARY KEY,
    "name" text,
    "inventory_number" text,
    "room_id" uuid,
    "status" text
);

CREATE TABLE IF NOT EXISTS "Booking" (
    "id" uuid PRIMARY KEY,
    "room_id" uuid,
    "user_id" uuid,
    "title" text,
    "start_time" timestamp,
    "end_time" timestamp,
    "status" text
)
