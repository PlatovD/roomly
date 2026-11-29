package io.github.platovd.roomly.domain.model;

import io.github.platovd.roomly.orm.annotation.Table;
import java.time.LocalDateTime;
import java.util.UUID;

@Table("Booking")
public class Booking extends BaseEntity {

    private UUID roomId;
    private UUID userId;
    private String title;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BookingStatus status;

    protected Booking() {

    }

    public Booking(
            UUID id,
            UUID roomId,
            UUID userId,
            String title,
            LocalDateTime startTime,
            LocalDateTime endTime,
            BookingStatus status
    ) {
        super(id);
        this.roomId = roomId;
        this.userId = userId;
        this.title = title;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public void cancel() {
        this.status = BookingStatus.CANCELLED;
    }

    public boolean isActive() {
        return status == BookingStatus.ACTIVE;
    }

    public UUID getRoomId() {
        return roomId;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public BookingStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "Booking{" +
                "roomId=" + roomId +
                ", userId=" + userId +
                ", title='" + title + '\'' +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", status=" + status +
                '}';
    }
}
