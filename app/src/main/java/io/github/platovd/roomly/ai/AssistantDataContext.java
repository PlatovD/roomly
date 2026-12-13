package io.github.platovd.roomly.ai;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.config.AiConfig;
import io.github.platovd.roomly.domain.model.Booking;
import io.github.platovd.roomly.domain.model.Equipment;
import io.github.platovd.roomly.domain.model.Room;
import io.github.platovd.roomly.domain.model.User;
import io.github.platovd.roomly.service.BookingService;
import io.github.platovd.roomly.service.EquipmentService;
import io.github.platovd.roomly.service.RoomService;
import io.github.platovd.roomly.service.UserService;

import java.util.List;
import java.util.function.Function;

@AutoCreate
public class AssistantDataContext {

    @AutoInject
    private AiConfig config;

    @AutoInject
    private RoomService roomService;

    @AutoInject
    private UserService userService;

    @AutoInject
    private EquipmentService equipmentService;

    @AutoInject
    private BookingService bookingService;

    public String snapshot() {
        try {
            List<Room> rooms = roomService.getAll();
            List<User> users = userService.getAll();
            List<Equipment> equipment = equipmentService.getAll();
            List<Booking> bookings = bookingService.getAll();

            Snapshot snapshot = new Snapshot(config.getDataLimitChars(), config.getDataItemsLimit());
            snapshot.line("Актуальный срез данных БД. Используй его для вопросов о текущих объектах.");
            snapshot.line("Всего: комнат=" + rooms.size()
                    + ", пользователей=" + users.size()
                    + ", оборудования=" + equipment.size()
                    + ", броней=" + bookings.size());

            snapshot.section("Комнаты", rooms, AssistantDataContext::roomLine);
            snapshot.section("Пользователи", users, AssistantDataContext::userLine);
            snapshot.section("Оборудование", equipment, AssistantDataContext::equipmentLine);
            snapshot.section("Брони", bookings, AssistantDataContext::bookingLine);

            String result = snapshot.finish();
            System.err.println("[ai] DB context loaded: rooms=" + rooms.size()
                    + " users=" + users.size()
                    + " equipment=" + equipment.size()
                    + " bookings=" + bookings.size()
                    + " chars=" + result.length());
            return result;
        } catch (RuntimeException e) {
            System.err.println("[ai] DB context unavailable: " + e);
            return "Актуальные данные БД сейчас недоступны.";
        }
    }

    private static String roomLine(Room room) {
        return "id=" + value(room.getId())
                + " | name=" + value(room.getName())
                + " | capacity=" + room.getCapacity()
                + " | floor=" + room.getFloor();
    }

    private static String userLine(User user) {
        return "id=" + value(user.getId())
                + " | fullName=" + value(user.getFullName())
                + " | email=" + value(user.getEmail())
                + " | department=" + value(user.getDepartment());
    }

    private static String equipmentLine(Equipment equipment) {
        return "id=" + value(equipment.getId())
                + " | name=" + value(equipment.getName())
                + " | inventoryNumber=" + value(equipment.getInventoryNumber())
                + " | roomId=" + value(equipment.getRoomId())
                + " | status=" + value(equipment.getStatus());
    }

    private static String bookingLine(Booking booking) {
        return "id=" + value(booking.getId())
                + " | roomId=" + value(booking.getRoomId())
                + " | userId=" + value(booking.getUserId())
                + " | title=" + value(booking.getTitle())
                + " | start=" + value(booking.getStartTime())
                + " | end=" + value(booking.getEndTime())
                + " | status=" + value(booking.getStatus());
    }

    private static String value(Object value) {
        if (value == null) {
            return "-";
        }
        return String.valueOf(value)
                .replaceAll("[\\r\\n]+", " ")
                .replace("|", "/");
    }

    private static final class Snapshot {

        private final StringBuilder text = new StringBuilder();
        private final int maxChars;
        private final int maxItems;
        private boolean truncated;

        private Snapshot(int maxChars, int maxItems) {
            this.maxChars = maxChars;
            this.maxItems = maxItems;
        }

        private void line(String value) {
            text.append(value).append('\n');
        }

        private <T> void section(String title, List<T> items, Function<T, String> mapper) {
            if (text.length() >= maxChars) {
                truncated = true;
                return;
            }

            text.append('\n').append(title).append(" (").append(items.size()).append("):\n");
            if (items.isEmpty()) {
                text.append("  (пусто)\n");
                return;
            }

            int shown = 0;
            for (T item : items) {
                String line = "- " + mapper.apply(item) + "\n";
                if (shown >= maxItems || text.length() + line.length() > maxChars) {
                    truncated = true;
                    break;
                }
                text.append(line);
                shown++;
            }

            if (shown < items.size()) {
                text.append("  ... показаны ").append(shown)
                        .append(" из ").append(items.size()).append('\n');
            }
        }

        private String finish() {
            if (truncated) {
                text.append("\n[Данные БД обрезаны: лимит ")
                        .append(maxChars).append(" символов и ")
                        .append(maxItems).append(" объектов на раздел]\n");
            }
            return text.toString();
        }
    }
}
