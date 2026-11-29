package io.github.platovd.roomly.service;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.domain.exception.NotFoundException;
import io.github.platovd.roomly.domain.exception.ValidationException;
import io.github.platovd.roomly.domain.model.Booking;
import io.github.platovd.roomly.domain.model.BookingStatus;
import io.github.platovd.roomly.orm.query.Operator;
import io.github.platovd.roomly.orm.query.QueryCriteria;
import io.github.platovd.roomly.repository.BookingRepository;
import io.github.platovd.roomly.repository.RoomRepository;
import io.github.platovd.roomly.repository.UserRepository;
import io.github.platovd.roomly.service.validator.BookingValidator;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@AutoCreate
public class BookingService {

    @AutoInject
    private BookingRepository bookingRepository;

    @AutoInject
    private RoomRepository roomRepository;

    @AutoInject
    private UserRepository userRepository;

    @AutoInject
    private BookingValidator bookingValidator;

    public Booking book(UUID roomId, UUID userId, String title, LocalDateTime startTime, LocalDateTime endTime) {
        bookingValidator.validateCreate(title, startTime, endTime);

        roomRepository.findById(roomId)
                .orElseThrow(() -> new NotFoundException("Room with id=" + roomId + " not found"));
        userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User with id=" + userId + " not found"));

        List<Booking> overlaps = findOverlappingBookings(roomId, startTime, endTime);
        bookingValidator.validateNoOverlap(roomId, startTime, endTime, overlaps, null);

        Booking booking = new Booking(null, roomId, userId, title.trim(), startTime, endTime, BookingStatus.ACTIVE);
        return bookingRepository.save(booking);
    }

    public Booking getById(UUID id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Booking with id=" + id + " not found"));
    }

    public List<Booking> getAll() {
        return bookingRepository.findAll().stream()
                .sorted(Comparator.comparing(Booking::getStartTime))
                .toList();
    }

    public List<Booking> getScheduleForRoom(UUID roomId) {
        roomRepository.findById(roomId)
                .orElseThrow(() -> new NotFoundException("Room with id=" + roomId + " not found"));

        return bookingRepository.findBy(
                        QueryCriteria.where("room_id", Operator.EQ, roomId)
                ).stream()
                .sorted(Comparator.comparing(Booking::getStartTime))
                .toList();
    }

    public Booking reschedule(UUID bookingId, LocalDateTime newStartTime, LocalDateTime newEndTime) {
        Booking existing = getById(bookingId);
        if (!existing.isActive()) {
            throw new ValidationException("Only active bookings can be rescheduled");
        }
        bookingValidator.validateTimeRange(newStartTime, newEndTime);

        List<Booking> overlaps = findOverlappingBookings(existing.getRoomId(), newStartTime, newEndTime);
        bookingValidator.validateNoOverlap(existing.getRoomId(), newStartTime, newEndTime, overlaps, bookingId);

        Booking updated = new Booking(
                existing.getId(),
                existing.getRoomId(),
                existing.getUserId(),
                existing.getTitle(),
                newStartTime,
                newEndTime,
                existing.getStatus()
        );
        return bookingRepository.save(updated);
    }

    public Booking cancel(UUID bookingId) {
        Booking existing = getById(bookingId);
        existing.cancel();
        return bookingRepository.save(existing);
    }

    public void delete(UUID id) {
        if (!bookingRepository.deleteById(id)) {
            throw new NotFoundException("Booking with id=" + id + " not found");
        }
    }

    private List<Booking> findOverlappingBookings(UUID roomId, LocalDateTime start, LocalDateTime end) {
        return bookingRepository.findBy(
                QueryCriteria.where("room_id", Operator.EQ, roomId)
                        .and("status", Operator.EQ, BookingStatus.ACTIVE)
                        .and("start_time", Operator.LT, end)
                        .and("end_time", Operator.GT, start)
        );
    }
}
