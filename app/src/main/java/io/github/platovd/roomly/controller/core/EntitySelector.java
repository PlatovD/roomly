package io.github.platovd.roomly.controller.core;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.platovd.roomly.domain.exception.NotFoundException;
import io.github.platovd.roomly.domain.exception.ValidationException;
import io.github.platovd.roomly.domain.model.BaseEntity;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;

@AutoCreate
public class EntitySelector {

    private static final int MAX_ITEMS = 10;

    public <T extends BaseEntity> UUID selectId(
            Request req,
            String paramName,
            String entityTitle,
            Supplier<List<T>> itemsSupplier,
            Function<T, String> labelFormatter
    ) {
        if (req.params().containsKey(paramName)) {
            return UUID.fromString(req.params().get(paramName));
        }

        if (req.fallbackPrompt() == null) {
            throw new ValidationException("Missing required parameter: " + paramName);
        }

        List<T> allItems = itemsSupplier.get();
        if (allItems.isEmpty()) {
            throw new NotFoundException("No " + entityTitle + " available to select");
        }

        List<T> limited = allItems.stream().limit(MAX_ITEMS).toList();
        System.out.println("Select " + entityTitle + (allItems.size() > MAX_ITEMS ? " (showing first " + MAX_ITEMS + "):" : ":"));
        for (int i = 0; i < limited.size(); i++) {
            T item = limited.get(i);
            System.out.printf("  [%d] %s (id=%s)%n", i + 1, labelFormatter.apply(item), item.getId());
        }

        String input = req.fallbackPrompt().apply("Enter number (1-" + limited.size() + ") or UUID");

        try {
            int index = Integer.parseInt(input);
            if (index >= 1 && index <= limited.size()) {
                return limited.get(index - 1).getId();
            }
            throw new ValidationException("Number out of range: " + index);
        } catch (NumberFormatException ignored) {
            return UUID.fromString(input);
        }
    }

    public <T extends BaseEntity> UUID selectOptionalId(
            Request req,
            String paramName,
            String entityTitle,
            Supplier<List<T>> itemsSupplier,
            Function<T, String> labelFormatter
    ) {
        if (req.params().containsKey(paramName)) {
            String raw = req.params().get(paramName);
            return raw.isBlank() ? null : UUID.fromString(raw);
        }
        if (req.fallbackPrompt() == null) {
            return null;
        }

        List<T> limited = itemsSupplier.get().stream().limit(MAX_ITEMS).toList();
        System.out.println("Select " + entityTitle + " (or press Enter for none):");
        System.out.println("  [0] None / Unassigned");
        for (int i = 0; i < limited.size(); i++) {
            T item = limited.get(i);
            System.out.printf("  [%d] %s (id=%s)%n", i + 1, labelFormatter.apply(item), item.getId());
        }

        String input = req.fallbackPrompt().apply("Enter number (0-" + limited.size() + ") or UUID");
        if (input.isBlank() || "0".equals(input)) {
            return null;
        }

        try {
            int index = Integer.parseInt(input);
            if (index >= 1 && index <= limited.size()) {
                return limited.get(index - 1).getId();
            }
            throw new ValidationException("Number out of range: " + index);
        } catch (NumberFormatException ignored) {
            return UUID.fromString(input);
        }
    }
}
