package io.github.platovd.roomly.orm.query;

public record Condition(
        String column,
        Operator operator,
        Object value
) {
}

